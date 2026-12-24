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
import java.nio.charset.Charset;
import java.security.MessageDigest;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Unidirectional ultra-low-latency transmitter for Galaxy S9 HUD (Casper-S9-HUD).
 * - Pure non-AOA USB CDC-ACM / Bulk L2 framing (0xAA 0x55, uint16 LE, CRC16-CCITT-FALSE).
 * - Zero network sockets (no UDP/TCP/HTTP/RNDIS).
 * - Fire-and-forget 20Hz telemetry & coalesced media JSON with 64-track LRU artwork cache.
 * - hud.conf 5-second hot reload with v1->v2 migration (hz=15 -> 20).
 *
 * Strictly compatible with Android 4.4.2 (API 19) / Java 7-8.
 */
final class HudSender {

    static final String CONF_NAME = "hud.conf";
    static final String HUD_MODE_FLAG_NAME = "hud-mode.flag";
    static final int CURRENT_CONF_VER = 2;
    static final int DEFAULT_HZ = 20;
    static final int MIN_HZ = 10;
    static final int MAX_HZ = 20;
    static final int MAX_ART_PX = 160;
    static final int ART_JPEG_QUALITY = 82;
    static final int LRU_MAX_TRACKS = 64;

    private static final Charset UTF8 = Charset.forName("UTF-8");
    private static final long CONF_RELOAD_MS = 5000L;
    private static final char[] HEX_LOWER = "0123456789abcdef".toCharArray();

    static final class Config {
        volatile boolean enabled = true;
        volatile int hz = DEFAULT_HZ;
        volatile boolean idMatchRequired = true;
        volatile boolean aaAutoReconnect = true;
        volatile int confVer = CURRENT_CONF_VER;

        Config copy() {
            Config c = new Config();
            c.enabled = this.enabled;
            c.hz = this.hz;
            c.idMatchRequired = this.idMatchRequired;
            c.aaAutoReconnect = this.aaAutoReconnect;
            c.confVer = this.confVer;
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
        this.usbHost.setHudModeEnabled(config.enabled);
        this.usbHost.setIdMatchRequired(config.idMatchRequired);
        writeHudModeFlag(config.enabled);
    }

    private void writeHudModeFlag(boolean enabled) {
        try {
            File dir = appCtx.getFilesDir();
            if (!dir.exists()) {
                dir.mkdirs();
            }
            File flag = new File(dir, HUD_MODE_FLAG_NAME);
            FileOutputStream fos = new FileOutputStream(flag);
            try {
                fos.write((enabled ? "1\n" : "0\n").getBytes(UTF8));
                fos.flush();
            } finally {
                try {
                    fos.close();
                } catch (Throwable ignored) {
                }
            }
            flag.setReadable(true, false);
        } catch (Throwable ignored) {
        }
    }

    HudUsbHost getUsbHost() {
        return usbHost;
    }

    String getUsbStatusText() {
        return usbHost.getStatusText();
    }

    String getConnectedVidPid() {
        return usbHost.getConnectedVidPid();
    }

    String getSelectedEndpointInfo() {
        return usbHost.getSelectedEndpointInfo();
    }

    int getConsecutiveErrors() {
        return usbHost.getConsecutiveErrors();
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
            boolean enabled = true;
            int hz = DEFAULT_HZ;
            boolean idMatchRequired = true;
            boolean aaAutoReconnect = true;
            int confVer = 0;
            BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), UTF8));
            try {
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
                    } else if ("hz".equals(k)) {
                        hz = parseIntRange(v, DEFAULT_HZ, MIN_HZ, MAX_HZ);
                    } else if ("id_match_gate".equals(k)) {
                        idMatchRequired = !("0".equals(v) || "false".equalsIgnoreCase(v) || "off".equalsIgnoreCase(v));
                    } else if ("aa_auto_reconnect".equals(k)) {
                        aaAutoReconnect = !("0".equals(v) || "false".equalsIgnoreCase(v) || "off".equalsIgnoreCase(v));
                    } else if ("conf_ver".equals(k)) {
                        confVer = parseIntRange(v, 0, 0, 999);
                    }
                    // Legacy network keys (host, udp_port, tcp_port, transport, chud_tcp) are ignored.
                }
            } finally {
                try {
                    br.close();
                } catch (Throwable ignored) {
                }
            }
            if (confVer < CURRENT_CONF_VER) {
                if (hz == 15) {
                    hz = DEFAULT_HZ;
                }
                config.enabled = enabled;
                config.hz = hz;
                config.idMatchRequired = idMatchRequired;
                config.aaAutoReconnect = aaAutoReconnect;
                config.confVer = CURRENT_CONF_VER;
                usbHost.setHudModeEnabled(enabled);
                usbHost.setIdMatchRequired(idMatchRequired);
                writeHudModeFlag(enabled);
                saveConfig(enabled, hz, idMatchRequired, aaAutoReconnect);
                return;
            }
            config.enabled = enabled;
            config.hz = hz;
            config.idMatchRequired = idMatchRequired;
            config.aaAutoReconnect = aaAutoReconnect;
            config.confVer = confVer;
            usbHost.setHudModeEnabled(enabled);
            usbHost.setIdMatchRequired(idMatchRequired);
            writeHudModeFlag(enabled);
        } catch (Throwable ignored) {
        }
    }

    boolean saveConfig(boolean enabled, int hz) {
        return saveConfig(enabled, hz, config.idMatchRequired, config.aaAutoReconnect);
    }

    boolean saveConfig(boolean enabled, int hz, boolean idMatchRequired, boolean aaAutoReconnect) {
        int safeHz = Math.max(MIN_HZ, Math.min(MAX_HZ, hz));
        String content = "enabled=" + (enabled ? "1" : "0") + "\n"
                + "hz=" + safeHz + "\n"
                + "id_match_gate=" + (idMatchRequired ? "1" : "0") + "\n"
                + "aa_auto_reconnect=" + (aaAutoReconnect ? "1" : "0") + "\n"
                + "conf_ver=" + CURRENT_CONF_VER + "\n";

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
            lastConfModified = dst.lastModified();
            lastConfCheckMs = SystemClock.elapsedRealtime();
            config.enabled = enabled;
            config.hz = safeHz;
            config.idMatchRequired = idMatchRequired;
            config.aaAutoReconnect = aaAutoReconnect;
            config.confVer = CURRENT_CONF_VER;
            usbHost.setHudModeEnabled(enabled);
            usbHost.setIdMatchRequired(idMatchRequired);
            writeHudModeFlag(enabled);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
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
        return buildTelemetryJson(seqVal, speedKmh, dir, distM, camLimit, camDistM, camSection, lanesJson,
                turnSignal, bcwLeft, bcwRight, "NONE", 0, "NONE", 0);
    }

    static String buildTelemetryJson(long seqVal, int speedKmh, String dir, int distM,
                                     int camLimit, int camDistM, boolean camSection, String lanesJson,
                                     String turnSignal, boolean bcwLeft, boolean bcwRight,
                                     String nextDir, int nextDistM, String thirdDir, int thirdDistM) {
        int spd = Math.max(0, Math.min(399, speedKmh));
        String safeDir = (dir != null && dir.length() > 0) ? dir : "NONE";
        String safeTurn = (turnSignal != null && turnSignal.length() > 0) ? turnSignal : "NONE";
        int safeDist = Math.max(0, distM);
        int safeCamLimit = Math.max(0, camLimit);
        int safeCamDist = Math.max(0, camDistM);

        StringBuilder sb = new StringBuilder(320);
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
        if (nextDir != null && nextDir.length() > 0 && !"NONE".equals(nextDir)) {
            sb.append(",\"next_dir\":\"").append(escapeJson(nextDir)).append("\"")
                    .append(",\"next_dist_m\":").append(Math.max(0, nextDistM));
        }
        if (thirdDir != null && thirdDir.length() > 0 && !"NONE".equals(thirdDir)) {
            sb.append(",\"third_dir\":\"").append(escapeJson(thirdDir)).append("\"")
                    .append(",\"third_dist_m\":").append(Math.max(0, thirdDistM));
        }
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

    boolean sendTelemetry(int speedKmh, String dir, int distM,
                          int camLimit, int camDistM, boolean camSection, String lanesJson) {
        return sendTelemetry(speedKmh, dir, distM, camLimit, camDistM, camSection, lanesJson, "NONE", false, false);
    }

    boolean sendTelemetry(int speedKmh, String dir, int distM,
                          int camLimit, int camDistM, boolean camSection, String lanesJson,
                          String turnSignal, boolean bcwLeft, boolean bcwRight) {
        return sendTelemetry(speedKmh, dir, distM, camLimit, camDistM, camSection, lanesJson,
                turnSignal, bcwLeft, bcwRight, "NONE", 0, "NONE", 0);
    }

    boolean sendTelemetry(int speedKmh, String dir, int distM,
                          int camLimit, int camDistM, boolean camSection, String lanesJson,
                          String turnSignal, boolean bcwLeft, boolean bcwRight,
                          String nextDir, int nextDistM, String thirdDir, int thirdDistM) {
        loadConfig(false);
        if (!config.enabled || closed) {
            return false;
        }
        long s = seq.incrementAndGet();
        String json = buildTelemetryJson(s, speedKmh, dir, distM, camLimit, camDistM, camSection, lanesJson,
                turnSignal, bcwLeft, bcwRight, nextDir, nextDistM, thirdDir, thirdDistM);
        if (usbHost.sendL2Json(HudUsbHost.L2_TYPE_HUD_JSON, json)) {
            txCount.incrementAndGet();
            return true;
        }
        txErrors.set(usbHost.getTotalTxErrors());
        return false;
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

        String mediaJson = buildMediaJson(trackId, job.title, job.artist, artB64);
        boolean ok = usbHost.sendL2Json(HudUsbHost.L2_TYPE_MEDIA_JSON, mediaJson);
        if (!ok) {
            lastMediaStatus = "USB L2 미디어 전송 실패 (" + usbHost.getStatusText() + ")";
            return;
        }
        if (artB64 != null) {
            synchronized (lruLock) {
                cachedTrackIds.put(trackId, Boolean.TRUE);
            }
            lastMediaStatus = "[USB-L2] 단방향 아트 포함 전송 (" + trackId + ")";
        } else {
            lastMediaStatus = "[USB-L2] 단방향 메타 전송 (" + trackId + ")";
        }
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
        usbHost.close();
        synchronized (mediaSignal) {
            mediaSignal.notifyAll();
        }
    }
}
