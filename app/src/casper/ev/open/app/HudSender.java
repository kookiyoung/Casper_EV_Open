package casper.ev.open.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.SystemClock;
import android.util.Base64;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.HttpURLConnection;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.NetworkInterface;
import java.net.Socket;
import java.net.URL;
import java.nio.charset.Charset;
import java.security.MessageDigest;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Independent ultra-low-latency transmitter for Galaxy S9 HUD (Casper-S9-HUD).
 * - UDP :50500 real-time telemetry (non-blocking, monotonic seq, single MTU JSON)
 * - HTTP POST /media or TCP NDJSON :50501 on a dedicated low-priority thread with coalescing
 * - 160x160 JPEG Base64 resize, 64-track LRU cache, single retry on "need_art":true
 * - USB RNDIS auto-discovery (/proc/net/route -> /proc/net/arp -> NetworkInterface)
 * - hud.conf 5-second hot reload
 *
 * Strictly compatible with Android 4.4.2 (API 19) / Java 7-8.
 */
final class HudSender {

    static final String CONF_NAME = "hud.conf";
    static final int DEFAULT_UDP_PORT = 50500;
    static final int DEFAULT_TCP_PORT = 50501;
    static final int DEFAULT_HZ = 15;
    static final int MIN_HZ = 10;
    static final int MAX_HZ = 20;
    static final int MAX_ART_PX = 160;
    static final int ART_JPEG_QUALITY = 82;
    static final int LRU_MAX_TRACKS = 64;

    private static final Charset UTF8 = Charset.forName("UTF-8");
    private static final String[] USB_IFACES = {"rndis0", "usb0", "ncm0"};
    private static final long CONF_RELOAD_MS = 5000L;
    private static final long RESOLVE_CACHE_MS = 8000L;
    private static final char[] HEX_LOWER = "0123456789abcdef".toCharArray();

    static final class Config {
        volatile boolean enabled = true;
        volatile String host = "auto";
        volatile int udpPort = DEFAULT_UDP_PORT;
        volatile int tcpPort = DEFAULT_TCP_PORT;
        volatile int hz = DEFAULT_HZ;
        volatile String transport = "usb"; // "usb" (AOA/Bulk direct), "auto", "http", or "tcp"
        volatile String chudTcp = ""; // Optional emulation-only CHUD TCP bridge (host:port)

        Config copy() {
            Config c = new Config();
            c.enabled = this.enabled;
            c.host = this.host;
            c.udpPort = this.udpPort;
            c.tcpPort = this.tcpPort;
            c.hz = this.hz;
            c.transport = this.transport;
            c.chudTcp = this.chudTcp;
            return c;
        }
    }

    private static final class PendingMedia {
        final String title;
        final String artist;
        final byte[] artBytes;
        final boolean forceArt;

        PendingMedia(String title, String artist, byte[] artBytes, boolean forceArt) {
            this.title = title != null ? title : "";
            this.artist = artist != null ? artist : "";
            this.artBytes = artBytes;
            this.forceArt = forceArt;
        }
    }

    private final Context appCtx;
    private final Config config = new Config();
    private final HudUsbHost usbHost;
    private long lastConfCheckMs = 0L;
    private long lastConfModified = -1L;

    private final AtomicLong seq = new AtomicLong(0L);
    private final AtomicLong txCount = new AtomicLong(0L);
    private final AtomicLong txErrors = new AtomicLong(0L);

    private volatile String resolvedHost = "";
    private volatile InetAddress cachedAddr = null;
    private volatile String cachedAddrHost = "";
    private volatile long lastResolveMs = 0L;
    private DatagramSocket udpSocket = null;

    private final Object lruLock = new Object();
    private final LinkedHashMap<String, Boolean> cachedTrackIds = new LinkedHashMap<String, Boolean>(LRU_MAX_TRACKS, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Boolean> eldest) {
            return size() > LRU_MAX_TRACKS;
        }
    };

    private final Object mediaSignal = new Object();
    private final AtomicReference<PendingMedia> pendingMedia = new AtomicReference<PendingMedia>(null);
    private Thread mediaThread = null;
    private volatile boolean closed = false;
    private volatile String lastMediaStatus = "대기 중";

    HudSender(Context ctx) {
        this.appCtx = ctx.getApplicationContext();
        this.usbHost = new HudUsbHost(this.appCtx);
        loadConfig(true);
    }

    HudUsbHost getUsbHost() {
        return usbHost;
    }

    String getUsbStatusText() {
        return usbHost.getStatusText();
    }

    boolean isUsbConnected() {
        return usbHost.isConnected();
    }

    File confFile() {
        return new File(appCtx.getFilesDir(), CONF_NAME);
    }

    Config getConfigSnapshot() {
        return config.copy();
    }

    long getSeq() {
        return seq.get();
    }

    long getTxCount() {
        return txCount.get();
    }

    long getTxErrors() {
        return txErrors.get();
    }

    String getResolvedHost() {
        return resolvedHost;
    }

    String getLastMediaStatus() {
        return lastMediaStatus;
    }

    int getLruCount() {
        synchronized (lruLock) {
            return cachedTrackIds.size();
        }
    }

    void clearMediaCache() {
        synchronized (lruLock) {
            cachedTrackIds.clear();
        }
        lastMediaStatus = "LRU 캐시 초기화됨";
    }

    void loadConfig(boolean force) {
        long now = SystemClock.elapsedRealtime();
        if (!force && (now - lastConfCheckMs) < CONF_RELOAD_MS) {
            return;
        }
        lastConfCheckMs = now;
        try {
            File f = confFile();
            if (!f.isFile()) {
                return;
            }
            long mod = f.lastModified();
            if (!force && mod == lastConfModified) {
                return;
            }
            lastConfModified = mod;
            BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), UTF8));
            try {
                boolean enabled = true;
                String host = "auto";
                int udpPort = DEFAULT_UDP_PORT;
                int tcpPort = DEFAULT_TCP_PORT;
                int hz = DEFAULT_HZ;
                String transport = "usb";
                String chudTcp = "";
                String line;
                while ((line = br.readLine()) != null) {
                    int hash = line.indexOf('#');
                    if (hash >= 0) {
                        line = line.substring(0, hash);
                    }
                    int eq = line.indexOf('=');
                    if (eq <= 0) {
                        continue;
                    }
                    String k = line.substring(0, eq).trim().toLowerCase(Locale.US);
                    String v = line.substring(eq + 1).trim();
                    if ("enabled".equals(k)) {
                        enabled = !("0".equals(v) || "false".equalsIgnoreCase(v) || "off".equalsIgnoreCase(v));
                    } else if ("host".equals(k)) {
                        if (v.length() > 0) {
                            host = v;
                        }
                    } else if ("udp_port".equals(k)) {
                        udpPort = parseIntRange(v, DEFAULT_UDP_PORT, 1, 65535);
                    } else if ("tcp_port".equals(k)) {
                        tcpPort = parseIntRange(v, DEFAULT_TCP_PORT, 1, 65535);
                    } else if ("hz".equals(k)) {
                        hz = parseIntRange(v, DEFAULT_HZ, MIN_HZ, MAX_HZ);
                    } else if ("transport".equals(k)) {
                        transport = normalizeTransport(v);
                    } else if ("chud_tcp".equals(k)) {
                        chudTcp = v;
                    }
                }
                String prevHost = config.host;
                config.enabled = enabled;
                config.host = host;
                config.udpPort = udpPort;
                config.tcpPort = tcpPort;
                config.hz = hz;
                config.transport = transport;
                config.chudTcp = chudTcp;
                usbHost.setDebugTcpEndpoint(chudTcp);
                if (!host.equals(prevHost)) {
                    lastResolveMs = 0L;
                    cachedAddr = null;
                    cachedAddrHost = "";
                }
            } finally {
                try {
                    br.close();
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
    }

    boolean saveConfig(boolean enabled, String host, int udpPort, int tcpPort, int hz, String transport) {
        String safeHost = (host != null && host.trim().length() > 0) ? host.trim() : "auto";
        int safeUdp = Math.max(1, Math.min(65535, udpPort));
        int safeTcp = Math.max(1, Math.min(65535, tcpPort));
        int safeHz = Math.max(MIN_HZ, Math.min(MAX_HZ, hz));
        String safeTrans = normalizeTransport(transport);

        String content = "enabled=" + (enabled ? "1" : "0") + "\n"
                + "host=" + safeHost + "\n"
                + "udp_port=" + safeUdp + "\n"
                + "tcp_port=" + safeTcp + "\n"
                + "hz=" + safeHz + "\n"
                + "transport=" + safeTrans + "\n"
                + (config.chudTcp != null && config.chudTcp.length() > 0 ? ("chud_tcp=" + config.chudTcp + "\n") : "");

        try {
            File dir = appCtx.getFilesDir();
            if (!dir.exists()) {
                dir.mkdirs();
            }
            File tmp = new File(dir, CONF_NAME + ".tmp");
            File dst = confFile();
            FileOutputStream fos = new FileOutputStream(tmp);
            try {
                fos.write(content.getBytes(UTF8));
                fos.flush();
            } finally {
                try {
                    fos.close();
                } catch (Throwable ignored) {
                }
            }
            if (!tmp.renameTo(dst)) {
                FileOutputStream fos2 = new FileOutputStream(dst);
                try {
                    fos2.write(content.getBytes(UTF8));
                    fos2.flush();
                } finally {
                    try {
                        fos2.close();
                    } catch (Throwable ignored) {
                    }
                }
                tmp.delete();
            }
            lastConfModified = -1L;
            lastResolveMs = 0L;
            cachedAddr = null;
            cachedAddrHost = "";
            closeUdpSocket();
            loadConfig(true);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    static String normalizeTransport(String raw) {
        if (raw == null) {
            return "usb";
        }
        String t = raw.trim().toLowerCase(Locale.US);
        if ("usb".equals(t) || "usb_aoa".equals(t) || "aoa".equals(t)) {
            return "usb";
        }
        if ("auto".equals(t)) {
            return "auto";
        }
        if ("tcp".equals(t)) {
            return "tcp";
        }
        if ("http".equals(t)) {
            return "http";
        }
        return "usb";
    }

    private static int parseIntRange(String s, int def, int min, int max) {
        try {
            int v = Integer.parseInt(s);
            return Math.max(min, Math.min(max, v));
        } catch (Throwable ignored) {
            return def;
        }
    }

    static String computeTrackId(String title, String artist) {
        String input = (title != null ? title : "") + "|" + (artist != null ? artist : "");
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] digest = md.digest(input.getBytes(UTF8));
            char[] hex = new char[16];
            for (int i = 0; i < 8; i++) {
                int b = digest[i] & 0xFF;
                hex[i * 2] = HEX_LOWER[b >>> 4];
                hex[i * 2 + 1] = HEX_LOWER[b & 0x0F];
            }
            return "sha1_" + new String(hex);
        } catch (Throwable ignored) {
            return "sha1_" + String.format(Locale.US, "%016x", Long.valueOf(input.hashCode() & 0xFFFFFFFFL));
        }
    }

    static String buildTelemetryJson(long seqVal, int speedKmh, String dir, int distM,
                                     int camLimit, int camDistM, boolean camSection, String lanesJson) {
        return buildTelemetryJson(seqVal, speedKmh, dir, distM, camLimit, camDistM, camSection, lanesJson,
                "NONE", false, false);
    }

    static String buildTelemetryJson(long seqVal, int speedKmh, String dir, int distM,
                                     int camLimit, int camDistM, boolean camSection, String lanesJson,
                                     String turnSignal, boolean bcwLeft, boolean bcwRight) {
        int spd = Math.max(0, Math.min(399, speedKmh));
        String safeDir = (dir != null && dir.length() > 0) ? dir : "NONE";
        String safeTurn = (turnSignal != null && turnSignal.length() > 0) ? turnSignal : "NONE";
        int safeDist = Math.max(0, distM);
        int safeCamLimit = Math.max(0, camLimit);
        int safeCamDist = Math.max(0, camDistM);

        StringBuilder sb = new StringBuilder(256);
        sb.append("{\"type\":\"telemetry\",\"seq\":").append(seqVal)
                .append(",\"speed_kmh\":").append(spd)
                .append(",\"dir\":\"").append(escapeJson(safeDir)).append("\"")
                .append(",\"dist_m\":").append(safeDist)
                .append(",\"cam_limit\":").append(safeCamLimit)
                .append(",\"cam_dist_m\":").append(safeCamDist)
                .append(",\"cam_section\":").append(camSection)
                .append(",\"turn_signal\":\"").append(escapeJson(safeTurn)).append("\"")
                .append(",\"bcw_left\":").append(bcwLeft)
                .append(",\"bcw_right\":").append(bcwRight);
        if (lanesJson != null && lanesJson.length() > 2 && lanesJson.charAt(0) == '[') {
            sb.append(",\"lanes\":").append(lanesJson);
        }
        sb.append('}');
        return sb.toString();
    }

    static String escapeJson(String s) {
        if (s == null || s.length() == 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder(s.length() + 8);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '\\':
                    sb.append("\\\\");
                    break;
                case '"':
                    sb.append("\\\"");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format(Locale.US, "\\u%04x", Integer.valueOf(c)));
                    } else {
                        sb.append(c);
                    }
                    break;
            }
        }
        return sb.toString();
    }

    static String parseLittleEndianIpv4Hex(String hex) {
        if (hex == null || hex.length() != 8) {
            return null;
        }
        try {
            long val = Long.parseLong(hex, 16);
            if (val == 0L) {
                return null;
            }
            int b0 = (int) (val & 0xFFL);
            int b1 = (int) ((val >>> 8) & 0xFFL);
            int b2 = (int) ((val >>> 16) & 0xFFL);
            int b3 = (int) ((val >>> 24) & 0xFFL);
            return b0 + "." + b1 + "." + b2 + "." + b3;
        } catch (Throwable ignored) {
            return null;
        }
    }

    String resolveTargetHost(boolean forceRefresh) {
        String cfgHost = config.host;
        if (cfgHost != null && cfgHost.length() > 0 && !"auto".equalsIgnoreCase(cfgHost)) {
            resolvedHost = cfgHost;
            return cfgHost;
        }
        long now = SystemClock.elapsedRealtime();
        if (!forceRefresh && resolvedHost.length() > 0 && (now - lastResolveMs) < RESOLVE_CACHE_MS) {
            return resolvedHost;
        }
        lastResolveMs = now;
        String found = findFromProcRoute();
        if (found == null) {
            found = findFromProcArp();
        }
        if (found == null) {
            found = findFromNetworkInterfaces();
        }
        resolvedHost = (found != null) ? found : "";
        return resolvedHost;
    }

    private static String findFromProcRoute() {
        File routeFile = new File("/proc/net/route");
        if (!routeFile.canRead()) {
            return null;
        }
        try {
            String[] best = new String[USB_IFACES.length];
            BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(routeFile), UTF8));
            try {
                String line = br.readLine(); // header
                while ((line = br.readLine()) != null) {
                    String[] cols = line.trim().split("\\s+");
                    if (cols.length < 3) {
                        continue;
                    }
                    String iface = cols[0];
                    int prio = ifacePriority(iface);
                    if (prio < 0) {
                        continue;
                    }
                    String gw = parseLittleEndianIpv4Hex(cols[2]);
                    if (gw != null && best[prio] == null) {
                        best[prio] = gw;
                    }
                }
            } finally {
                try {
                    br.close();
                } catch (Throwable ignored) {
                }
            }
            for (int i = 0; i < best.length; i++) {
                if (best[i] != null) {
                    return best[i];
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static String findFromProcArp() {
        File arpFile = new File("/proc/net/arp");
        if (!arpFile.canRead()) {
            return null;
        }
        try {
            String[] best = new String[USB_IFACES.length];
            BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(arpFile), UTF8));
            try {
                String line = br.readLine(); // header
                while ((line = br.readLine()) != null) {
                    String[] cols = line.trim().split("\\s+");
                    if (cols.length < 6) {
                        continue;
                    }
                    String ip = cols[0];
                    String flags = cols[2];
                    String mac = cols[3];
                    String iface = cols[5];
                    int prio = ifacePriority(iface);
                    if (prio < 0) {
                        continue;
                    }
                    if ("0x0".equals(flags) || "00:00:00:00:00:00".equals(mac)) {
                        continue;
                    }
                    if (ip.indexOf('.') > 0 && best[prio] == null) {
                        best[prio] = ip;
                    }
                }
            } finally {
                try {
                    br.close();
                } catch (Throwable ignored) {
                }
            }
            for (int i = 0; i < best.length; i++) {
                if (best[i] != null) {
                    return best[i];
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static String findFromNetworkInterfaces() {
        try {
            String[] best = new String[USB_IFACES.length];
            Enumeration<NetworkInterface> ifaces = NetworkInterface.getNetworkInterfaces();
            while (ifaces != null && ifaces.hasMoreElements()) {
                NetworkInterface ni = ifaces.nextElement();
                if (ni == null || !ni.isUp()) {
                    continue;
                }
                int prio = ifacePriority(ni.getName());
                if (prio < 0) {
                    continue;
                }
                Enumeration<InetAddress> addrs = ni.getInetAddresses();
                while (addrs != null && addrs.hasMoreElements()) {
                    InetAddress a = addrs.nextElement();
                    if (!(a instanceof Inet4Address) || a.isLoopbackAddress()) {
                        continue;
                    }
                    String ip = a.getHostAddress();
                    if (ip == null) {
                        continue;
                    }
                    if (ip.startsWith("192.168.42.")) {
                        best[prio] = "192.168.42.129";
                        break;
                    }
                    int lastDot = ip.lastIndexOf('.');
                    if (lastDot > 0 && isPrivateIpv4(ip) && best[prio] == null) {
                        best[prio] = ip.substring(0, lastDot + 1) + "1";
                    }
                }
            }
            for (int i = 0; i < best.length; i++) {
                if (best[i] != null) {
                    return best[i];
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static int ifacePriority(String name) {
        if (name == null) {
            return -1;
        }
        for (int i = 0; i < USB_IFACES.length; i++) {
            if (USB_IFACES[i].equals(name)) {
                return i;
            }
        }
        return -1;
    }

    private static boolean isPrivateIpv4(String ip) {
        return ip.startsWith("10.") || ip.startsWith("192.168.") || ip.startsWith("172.");
    }

    private void closeUdpSocket() {
        DatagramSocket s = udpSocket;
        udpSocket = null;
        if (s != null) {
            try {
                s.close();
            } catch (Throwable ignored) {
            }
        }
    }

    boolean sendTelemetry(int speedKmh, String dir, int distM,
                          int camLimit, int camDistM, boolean camSection, String lanesJson) {
        return sendTelemetry(speedKmh, dir, distM, camLimit, camDistM, camSection, lanesJson, "NONE", false, false);
    }

    boolean sendTelemetry(int speedKmh, String dir, int distM,
                          int camLimit, int camDistM, boolean camSection, String lanesJson,
                          String turnSignal, boolean bcwLeft, boolean bcwRight) {
        loadConfig(false);
        if (!config.enabled || closed) {
            return false;
        }
        String mode = normalizeTransport(config.transport);
        long s = seq.incrementAndGet();
        String json = buildTelemetryJson(s, speedKmh, dir, distM, camLimit, camDistM, camSection, lanesJson,
                turnSignal, bcwLeft, bcwRight);

        if ("usb".equals(mode) || "auto".equals(mode)) {
            if (usbHost.sendJsonFrame(HudUsbHost.TYPE_TELEMETRY, json, 200)) {
                resolvedHost = "USB-AOA";
                txCount.incrementAndGet();
                return true;
            }
            if ("usb".equals(mode)) {
                resolvedHost = usbHost.getStatusText();
                return false;
            }
        }

        String host = resolveTargetHost(false);
        if (host == null || host.length() == 0) {
            return false;
        }
        try {
            InetAddress addr = cachedAddr;
            if (addr == null || !host.equals(cachedAddrHost)) {
                addr = InetAddress.getByName(host);
                cachedAddr = addr;
                cachedAddrHost = host;
            }
            DatagramSocket sock = udpSocket;
            if (sock == null || sock.isClosed()) {
                sock = new DatagramSocket();
                udpSocket = sock;
            }
            byte[] buf = json.getBytes(UTF8);
            DatagramPacket pkt = new DatagramPacket(buf, buf.length, addr, config.udpPort);
            sock.send(pkt);
            txCount.incrementAndGet();
            return true;
        } catch (Throwable ignored) {
            txErrors.incrementAndGet();
            closeUdpSocket();
            lastResolveMs = 0L;
            cachedAddr = null;
            cachedAddrHost = "";
            return false;
        }
    }

    boolean sendCameraFrame(int format, int width, int height, int camSeq, long sentElapsedMs, byte[] data, int offset, int length) {
        if (closed || !config.enabled) {
            return false;
        }
        return usbHost.sendCameraFrame(format, width, height, camSeq, sentElapsedMs, data, offset, length);
    }

    boolean sendPreFramedCamera(byte[] frameBuf, int totalLen) {
        if (closed || !config.enabled) {
            return false;
        }
        return usbHost.sendPreFramed(frameBuf, totalLen, 350);
    }

    void sendMediaAsync(String title, String artist, byte[] artBytes, boolean forceArt) {
        loadConfig(false);
        if (!config.enabled || closed) {
            return;
        }
        byte[] artCopy = null;
        if (artBytes != null && artBytes.length > 0) {
            artCopy = new byte[artBytes.length];
            System.arraycopy(artBytes, 0, artCopy, 0, artBytes.length);
        }
        pendingMedia.set(new PendingMedia(title, artist, artCopy, forceArt));
        synchronized (mediaSignal) {
            if (mediaThread == null || !mediaThread.isAlive()) {
                mediaThread = new Thread(mediaWorker, "casper-hud-media");
                mediaThread.setPriority(Thread.MIN_PRIORITY + 1);
                mediaThread.setDaemon(true);
                mediaThread.start();
            }
            mediaSignal.notifyAll();
        }
    }

    private final Runnable mediaWorker = new Runnable() {
        @Override
        public void run() {
            while (!closed) {
                PendingMedia job = pendingMedia.getAndSet(null);
                if (job == null) {
                    synchronized (mediaSignal) {
                        if (closed) {
                            break;
                        }
                        if (pendingMedia.get() == null) {
                            try {
                                mediaSignal.wait(5000L);
                            } catch (InterruptedException ignored) {
                            }
                        }
                    }
                    continue;
                }
                try {
                    dispatchMediaJob(job);
                } catch (Throwable t) {
                    lastMediaStatus = "전송 예외: " + t.getClass().getSimpleName();
                }
            }
        }
    };

    private void dispatchMediaJob(PendingMedia job) {
        loadConfig(false);
        if (!config.enabled) {
            return;
        }
        String mode = normalizeTransport(config.transport);
        boolean useUsb = "usb".equals(mode) || ("auto".equals(mode) && usbHost.ensureConnected(false));
        String host = useUsb ? "USB-AOA" : resolveTargetHost(false);
        if (!useUsb && (host == null || host.length() == 0)) {
            lastMediaStatus = "S9 대상 미연결 (" + usbHost.getStatusText() + ")";
            return;
        }
        String trackId = computeTrackId(job.title, job.artist);
        boolean inCache;
        synchronized (lruLock) {
            inCache = cachedTrackIds.containsKey(trackId);
        }
        boolean includeArt = job.artBytes != null && job.artBytes.length > 0 && (job.forceArt || !inCache);
        String artB64 = null;
        if (includeArt) {
            artB64 = encodeResizedJpegBase64(job.artBytes);
        }

        String resp = useUsb
                ? usbHost.sendMediaAndWaitAck(buildMediaJson(trackId, job.title, job.artist, artB64), 2000L)
                : sendMediaOnce(host, config.tcpPort, mode, trackId, job.title, job.artist, artB64);
        if (resp == null) {
            lastMediaStatus = useUsb ? ("USB 미디어 전송 실패 (" + usbHost.getStatusText() + ")") : ("전송 실패 (" + host + ":" + config.tcpPort + ")");
            return;
        }
        if (resp.contains("\"art_cached\":true")) {
            synchronized (lruLock) {
                cachedTrackIds.put(trackId, Boolean.TRUE);
            }
            lastMediaStatus = (useUsb ? "[USB] " : "") + (artB64 != null ? "아트 포함 전송 완료" : "캐시 히트 전송 완료") + " (" + trackId + ")";
            return;
        }
        // Single retry with artwork if S9 reported need_art:true
        if (artB64 == null && job.artBytes != null && job.artBytes.length > 0 && resp.contains("\"need_art\":true")) {
            String retryArt = encodeResizedJpegBase64(job.artBytes);
            String retryResp = useUsb
                    ? usbHost.sendMediaAndWaitAck(buildMediaJson(trackId, job.title, job.artist, retryArt), 2000L)
                    : sendMediaOnce(host, config.tcpPort, mode, trackId, job.title, job.artist, retryArt);
            if (retryResp != null && retryResp.contains("\"art_cached\":true")) {
                synchronized (lruLock) {
                    cachedTrackIds.put(trackId, Boolean.TRUE);
                }
                lastMediaStatus = (useUsb ? "[USB] " : "") + "need_art 재전송 성공 (" + trackId + ")";
            } else {
                lastMediaStatus = (useUsb ? "[USB] " : "") + "need_art 재전송 실패 (" + trackId + ")";
            }
            return;
        }
        lastMediaStatus = (useUsb ? "[USB] " : "") + "응답 수신 (" + trackId + ")";
    }

    private static String buildMediaJson(String trackId, String title, String artist, String artB64) {
        StringBuilder sb = new StringBuilder(artB64 != null ? artB64.length() + 192 : 192);
        sb.append("{\"type\":\"media\",\"track_id\":\"").append(escapeJson(trackId)).append("\"")
                .append(",\"title\":\"").append(escapeJson(title)).append("\"")
                .append(",\"artist\":\"").append(escapeJson(artist)).append("\"");
        if (artB64 != null && artB64.length() > 0) {
            sb.append(",\"art_b64\":\"").append(artB64).append("\"");
        }
        sb.append('}');
        return sb.toString();
    }

    private static String sendMediaOnce(String host, int port, String transport,
                                        String trackId, String title, String artist, String artB64) {
        String json = buildMediaJson(trackId, title, artist, artB64);
        if ("tcp".equalsIgnoreCase(transport)) {
            return sendMediaTcp(host, port, json);
        }
        return sendMediaHttp(host, port, json);
    }

    private static String sendMediaHttp(String host, int port, String json) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL("http://" + host + ":" + port + "/media");
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(1500);
            conn.setReadTimeout(3000);
            conn.setDoOutput(true);
            byte[] payload = json.getBytes(UTF8);
            conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            conn.setFixedLengthStreamingMode(payload.length);
            OutputStream out = conn.getOutputStream();
            try {
                out.write(payload);
                out.flush();
            } finally {
                try {
                    out.close();
                } catch (Throwable ignored) {
                }
            }
            int code = conn.getResponseCode();
            if (code >= 200 && code < 300) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), UTF8));
                try {
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = in.readLine()) != null) {
                        sb.append(line);
                    }
                    return sb.toString();
                } finally {
                    try {
                        in.close();
                    } catch (Throwable ignored) {
                    }
                }
            }
            return null;
        } catch (Throwable ignored) {
            return null;
        } finally {
            if (conn != null) {
                try {
                    conn.disconnect();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static String sendMediaTcp(String host, int port, String json) {
        Socket socket = new Socket();
        try {
            socket.connect(new InetSocketAddress(host, port), 1500);
            socket.setSoTimeout(3000);
            OutputStream out = socket.getOutputStream();
            out.write((json + "\n").getBytes(UTF8));
            out.flush();
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), UTF8));
            return in.readLine();
        } catch (Throwable ignored) {
            return null;
        } finally {
            try {
                socket.close();
            } catch (Throwable ignored) {
            }
        }
    }

    static String encodeResizedJpegBase64(byte[] rawBytes) {
        if (rawBytes == null || rawBytes.length == 0) {
            return null;
        }
        Bitmap src = null;
        Bitmap scaled = null;
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.length, bounds);
            int w = bounds.outWidth;
            int h = bounds.outHeight;
            if (w <= 0 || h <= 0) {
                return null;
            }
            int sample = 1;
            while ((w / sample) > MAX_ART_PX * 2 || (h / sample) > MAX_ART_PX * 2) {
                sample <<= 1;
            }
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            opts.inPreferredConfig = Bitmap.Config.RGB_565;
            src = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.length, opts);
            if (src == null) {
                return null;
            }
            Bitmap target = src;
            int sw = src.getWidth();
            int sh = src.getHeight();
            int maxDim = Math.max(sw, sh);
            if (maxDim > MAX_ART_PX) {
                float ratio = MAX_ART_PX / (float) maxDim;
                int nw = Math.max(1, Math.round(sw * ratio));
                int nh = Math.max(1, Math.round(sh * ratio));
                scaled = Bitmap.createScaledBitmap(src, nw, nh, true);
                target = scaled;
            }
            ByteArrayOutputStream baos = new ByteArrayOutputStream(4096);
            if (!target.compress(Bitmap.CompressFormat.JPEG, ART_JPEG_QUALITY, baos)) {
                return null;
            }
            return Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP);
        } catch (Throwable ignored) {
            return null;
        } finally {
            if (scaled != null && scaled != src && !scaled.isRecycled()) {
                scaled.recycle();
            }
            if (src != null && !src.isRecycled()) {
                src.recycle();
            }
        }
    }

    void close() {
        closed = true;
        closeUdpSocket();
        usbHost.close();
        synchronized (mediaSignal) {
            mediaSignal.notifyAll();
        }
    }
}
