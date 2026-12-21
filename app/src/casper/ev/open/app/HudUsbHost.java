package casper.ev.open.app;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.hardware.usb.UsbConstants;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbDeviceConnection;
import android.hardware.usb.UsbEndpoint;
import android.hardware.usb.UsbInterface;
import android.hardware.usb.UsbManager;
import android.os.SystemClock;
import android.util.Log;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Direct USB AOA / Bulk Host transport for Gen5W -> Galaxy S9 HUD.
 * - Keeps main-phone Wireless Android Auto undisturbed (no Wi-Fi/tethering/BT needed).
 * - Switches Samsung S9 (VID 0x04E8) into custom AOA profile (CasperEV / CasperS9HUD)
 *   and opens USB Bulk IN/OUT stream, or uses an already-exposed vendor Bulk interface.
 * - Writes world-readable hud-usb-aoa.mark so wireless-mod UsbCarPlayFirst ignores our S9 AOA device.
 * - Uses CHUD binary length-prefixed framing matching Casper-S9-HUD UsbFrameCodec.kt.
 *
 * Strictly Android 4.4.2 (API 19) / Java 7-8 compatible.
 */
final class HudUsbHost {

    static final String TAG = "CasperHUD-USB";
    static final String ACTION_USB_PERMISSION = "casper.ev.open.app.HUD_USB_PERMISSION";
    static final String AOA_MARK_FILE = "hud-usb-aoa.mark";

    static final int VID_SAMSUNG = 0x04E8;
    static final int VID_GOOGLE_AOA = 0x18D1;
    static final int PID_AOA_MIN = 0x2D00;
    static final int PID_AOA_MAX = 0x2D05;
    static final int VID_APPLE = 0x05AC;

    static final String AOA_MANUFACTURER = "CasperEV";
    static final String AOA_MODEL = "CasperS9HUD";
    static final String AOA_DESCRIPTION = "Casper EV Open HUD Link";
    static final String AOA_VERSION = "1.0";
    static final String AOA_URI = "https://github.com/kookiyoung/Casper_EV_Open";
    static final String AOA_SERIAL = "CASPER-HUD-01";

    static final byte MAGIC_0 = 0x43; // 'C'
    static final byte MAGIC_1 = 0x48; // 'H'
    static final byte MAGIC_2 = 0x55; // 'U'
    static final byte MAGIC_3 = 0x44; // 'D'
    static final int HEADER_SIZE = 9;
    static final int MAX_PAYLOAD_BYTES = 2 * 1024 * 1024;

    static final byte TYPE_TELEMETRY = 0x01;
    static final byte TYPE_MEDIA = 0x02;
    static final byte TYPE_MEDIA_ACK = 0x03;
    static final byte TYPE_CAMERA = 0x04;
    static final byte TYPE_CAMERA_ACK = 0x05;

    static final int CAM_FMT_JPEG = 1;
    static final int CAM_FMT_NV21 = 2;
    static final int CAM_FMT_RGB565 = 3;
    static final int CAM_HEADER_SIZE = 17;

    private static final int CHUNK_SIZE = 16384;
    private static final Charset UTF8 = Charset.forName("UTF-8");

    static final class CameraAckSnapshot {
        volatile int seq;
        volatile int fmt;
        volatile int rxBytes;
        volatile float decodeMs;
        volatile float fps;
        volatile float kbps;
        volatile long rttMs;
        volatile long receivedAtMs;
    }

    private final Context appCtx;
    private final UsbManager usbManager;
    private final Object connLock = new Object();
    private final Object txLock = new Object();
    private final Object ackLock = new Object();

    private UsbDevice activeDevice;
    private UsbDeviceConnection connection;
    private UsbInterface claimedInterface;
    private UsbEndpoint epOut;
    private UsbEndpoint epIn;
    private Thread rxThread;

    // Optional emulation-only persistent CHUD TCP bridge (configured via chud_tcp=host:port in hud.conf)
    private volatile String debugTcpEndpoint = "";
    private Socket debugSocket;
    private OutputStream debugOut;
    private InputStream debugIn;
    private Thread debugRxThread;

    private volatile boolean closed = false;
    private volatile String statusText = "USB 대기 중";
    private volatile long lastConnectAttemptMs = 0L;
    private volatile long lastMarkTouchMs = 0L;
    private volatile long lastAoaSwitchMs = 0L;

    private String pendingMediaAck = null;
    private final CameraAckSnapshot lastCamAck = new CameraAckSnapshot();

    HudUsbHost(Context ctx) {
        this.appCtx = ctx.getApplicationContext();
        UsbManager mgr = null;
        try {
            mgr = (UsbManager) appCtx.getSystemService(Context.USB_SERVICE);
        } catch (Throwable ignored) {
        }
        this.usbManager = mgr;
    }

    void setDebugTcpEndpoint(String hostPort) {
        String clean = hostPort != null ? hostPort.trim() : "";
        if (!clean.equals(debugTcpEndpoint)) {
            debugTcpEndpoint = clean;
            synchronized (connLock) {
                closeDebugTcpLocked();
            }
        }
    }

    boolean isConnected() {
        synchronized (connLock) {
            return (connection != null && epOut != null) || (debugSocket != null && debugOut != null && !debugSocket.isClosed());
        }
    }

    String getStatusText() {
        return statusText;
    }

    CameraAckSnapshot getLastCameraAck() {
        return lastCamAck;
    }

    static byte[] encodeFrame(byte type, byte[] payload) {
        int len = payload != null ? payload.length : 0;
        byte[] out = new byte[HEADER_SIZE + len];
        out[0] = MAGIC_0;
        out[1] = MAGIC_1;
        out[2] = MAGIC_2;
        out[3] = MAGIC_3;
        out[4] = type;
        out[5] = (byte) ((len >>> 24) & 0xFF);
        out[6] = (byte) ((len >>> 16) & 0xFF);
        out[7] = (byte) ((len >>> 8) & 0xFF);
        out[8] = (byte) (len & 0xFF);
        if (len > 0) {
            System.arraycopy(payload, 0, out, HEADER_SIZE, len);
        }
        return out;
    }

    static byte[] encodeCameraPayload(int format, int width, int height, int seq, long sentElapsedMs, byte[] pixelBytes, int offset, int length) {
        int safeLen = (pixelBytes != null && length > 0) ? length : 0;
        byte[] out = new byte[CAM_HEADER_SIZE + safeLen];
        out[0] = (byte) (format & 0xFF);
        out[1] = (byte) ((width >>> 8) & 0xFF);
        out[2] = (byte) (width & 0xFF);
        out[3] = (byte) ((height >>> 8) & 0xFF);
        out[4] = (byte) (height & 0xFF);
        out[5] = (byte) ((seq >>> 24) & 0xFF);
        out[6] = (byte) ((seq >>> 16) & 0xFF);
        out[7] = (byte) ((seq >>> 8) & 0xFF);
        out[8] = (byte) (seq & 0xFF);
        for (int i = 0; i < 8; i++) {
            out[9 + i] = (byte) ((sentElapsedMs >>> ((7 - i) * 8)) & 0xFFL);
        }
        if (safeLen > 0) {
            System.arraycopy(pixelBytes, offset, out, CAM_HEADER_SIZE, safeLen);
        }
        return out;
    }

    static void writeFrameHeader(byte[] out, byte type, int payloadLen) {
        out[0] = MAGIC_0;
        out[1] = MAGIC_1;
        out[2] = MAGIC_2;
        out[3] = MAGIC_3;
        out[4] = type;
        out[5] = (byte) ((payloadLen >>> 24) & 0xFF);
        out[6] = (byte) ((payloadLen >>> 16) & 0xFF);
        out[7] = (byte) ((payloadLen >>> 8) & 0xFF);
        out[8] = (byte) (payloadLen & 0xFF);
    }

    static void writeCameraHeader(byte[] out, int offset, int format, int width, int height, int seq, long sentElapsedMs) {
        out[offset] = (byte) (format & 0xFF);
        out[offset + 1] = (byte) ((width >>> 8) & 0xFF);
        out[offset + 2] = (byte) (width & 0xFF);
        out[offset + 3] = (byte) ((height >>> 8) & 0xFF);
        out[offset + 4] = (byte) (height & 0xFF);
        out[offset + 5] = (byte) ((seq >>> 24) & 0xFF);
        out[offset + 6] = (byte) ((seq >>> 16) & 0xFF);
        out[offset + 7] = (byte) ((seq >>> 8) & 0xFF);
        out[offset + 8] = (byte) (seq & 0xFF);
        for (int i = 0; i < 8; i++) {
            out[offset + 9 + i] = (byte) ((sentElapsedMs >>> ((7 - i) * 8)) & 0xFFL);
        }
    }

    boolean ensureConnected(boolean forceNow) {
        if (closed) {
            return false;
        }
        String dbg = debugTcpEndpoint;
        if (dbg != null && dbg.length() > 0) {
            if (ensureDebugTcpConnected(dbg, forceNow)) {
                return true;
            }
        }
        if (usbManager == null) {
            return false;
        }
        synchronized (connLock) {
            if (connection != null && epOut != null) {
                touchAoaMark(false);
                return true;
            }
        }
        long now = SystemClock.elapsedRealtime();
        if (!forceNow && (now - lastConnectAttemptMs) < 2000L) {
            return false;
        }
        lastConnectAttemptMs = now;

        HashMap<String, UsbDevice> list;
        try {
            list = usbManager.getDeviceList();
        } catch (Throwable t) {
            statusText = "USB 목록 오류: " + t.getClass().getSimpleName();
            return false;
        }
        if (list == null || list.isEmpty()) {
            statusText = "USB 미연결 (04e8 미감지)";
            return false;
        }

        // Priority 1: Already in Google AOA mode (0x18D1:0x2D00..0x2D05)
        UsbDevice aoaDev = null;
        UsbDevice samsungDev = null;
        for (UsbDevice dev : list.values()) {
            if (dev == null) {
                continue;
            }
            int vid = dev.getVendorId();
            int pid = dev.getProductId();
            if (vid == VID_GOOGLE_AOA && pid >= PID_AOA_MIN && pid <= PID_AOA_MAX) {
                aoaDev = dev;
                break;
            }
            if (vid == VID_SAMSUNG && samsungDev == null) {
                samsungDev = dev;
            }
        }

        if (aoaDev != null) {
            if (!usbManager.hasPermission(aoaDev)) {
                statusText = String.format(Locale.US, "AOA %04x:%04x 권한 필요", aoaDev.getVendorId(), aoaDev.getProductId());
                return false;
            }
            return openBulkDevice(aoaDev, true);
        }

        if (samsungDev != null) {
            if (!usbManager.hasPermission(samsungDev)) {
                statusText = String.format(Locale.US, "삼성 %04x:%04x 감지 (권한 필요)", samsungDev.getVendorId(), samsungDev.getProductId());
                return false;
            }
            // Attempt AOA switch (throttled so we don't spam while device re-enumerates)
            if ((now - lastAoaSwitchMs) >= 3000L) {
                lastAoaSwitchMs = now;
                if (switchDeviceToAoa(samsungDev)) {
                    statusText = "삼성 04e8 -> AOA 전환 전송됨 (재인식 대기)";
                    return false;
                }
            }
            // Fallback: try direct vendor bulk interface if present on Samsung device
            if (openBulkDevice(samsungDev, false)) {
                return true;
            }
            statusText = String.format(Locale.US, "삼성 %04x:%04x AOA 전환 대기", samsungDev.getVendorId(), samsungDev.getProductId());
            return false;
        }

        statusText = "USB 장치 " + list.size() + "개 (04e8/AOA 없음)";
        return false;
    }

    String requestPermissionForCandidate(Context ctx) {
        if (usbManager == null) {
            return "UsbManager 없음";
        }
        try {
            HashMap<String, UsbDevice> list = usbManager.getDeviceList();
            if (list == null || list.isEmpty()) {
                return "연결된 USB 장치 없음";
            }
            UsbDevice target = null;
            for (UsbDevice dev : list.values()) {
                if (dev == null) {
                    continue;
                }
                int vid = dev.getVendorId();
                int pid = dev.getProductId();
                if (vid == VID_GOOGLE_AOA && pid >= PID_AOA_MIN && pid <= PID_AOA_MAX) {
                    target = dev;
                    break;
                }
                if (vid == VID_SAMSUNG && target == null) {
                    target = dev;
                }
            }
            if (target == null) {
                return "삼성(04e8) 또는 AOA(18d1) 장치 없음";
            }
            if (usbManager.hasPermission(target)) {
                boolean ok = ensureConnected(true);
                return ok ? "권한 있음 · 즉시 연결 성공" : ("권한 있음 · " + statusText);
            }
            Intent permIntent = new Intent(ACTION_USB_PERMISSION);
            permIntent.setPackage(appCtx.getPackageName());
            PendingIntent pi = PendingIntent.getBroadcast(ctx != null ? ctx : appCtx, 0, permIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            usbManager.requestPermission(target, pi);
            return String.format(Locale.US, "권한 요청 발송 (%04x:%04x)", target.getVendorId(), target.getProductId());
        } catch (Throwable t) {
            return "권한 요청 실패: " + t.getClass().getSimpleName();
        }
    }

    private boolean switchDeviceToAoa(UsbDevice dev) {
        UsbDeviceConnection conn = null;
        try {
            conn = usbManager.openDevice(dev);
            if (conn == null) {
                return false;
            }
            byte[] verBuf = new byte[2];
            int verLen = conn.controlTransfer(0xC0, 51, 0, 0, verBuf, 2, 1000);
            if (verLen < 2) {
                Log.w(TAG, "AOA GET_PROTOCOL failed len=" + verLen);
                return false;
            }
            int proto = (verBuf[0] & 0xFF) | ((verBuf[1] & 0xFF) << 8);
            if (proto < 1) {
                Log.w(TAG, "AOA unsupported protocol=" + proto);
                return false;
            }

            // Mark BEFORE REQ 53 so wireless-mod UsbCarPlayFirst ignores the upcoming 18d1:2d00 attach!
            touchAoaMark(true);

            sendAoaString(conn, 0, AOA_MANUFACTURER);
            sendAoaString(conn, 1, AOA_MODEL);
            sendAoaString(conn, 2, AOA_DESCRIPTION);
            sendAoaString(conn, 3, AOA_VERSION);
            sendAoaString(conn, 4, AOA_URI);
            sendAoaString(conn, 5, AOA_SERIAL);

            int startRes = conn.controlTransfer(0x40, 53, 0, 0, null, 0, 1000);
            Log.i(TAG, String.format(Locale.US, "AOA switch sent to %04x:%04x proto=%d res=%d",
                    dev.getVendorId(), dev.getProductId(), proto, startRes));
            return startRes >= 0;
        } catch (Throwable t) {
            Log.w(TAG, "AOA switch error: " + t.getMessage());
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static void sendAoaString(UsbDeviceConnection conn, int index, String val) {
        byte[] raw = (val + "\0").getBytes(UTF8);
        conn.controlTransfer(0x40, 52, 0, index, raw, raw.length, 1000);
    }

    private boolean openBulkDevice(UsbDevice dev, boolean isAoa) {
        UsbInterface chosenIf = null;
        UsbEndpoint foundOut = null;
        UsbEndpoint foundIn = null;

        int ifCount = dev.getInterfaceCount();
        for (int i = 0; i < ifCount; i++) {
            UsbInterface uif = dev.getInterface(i);
            if (!isAoa && uif.getInterfaceClass() != UsbConstants.USB_CLASS_VENDOR_SPEC) {
                continue;
            }
            UsbEndpoint out = null;
            UsbEndpoint in = null;
            for (int e = 0; e < uif.getEndpointCount(); e++) {
                UsbEndpoint ep = uif.getEndpoint(e);
                if (ep.getType() == UsbConstants.USB_ENDPOINT_XFER_BULK) {
                    if (ep.getDirection() == UsbConstants.USB_DIR_OUT && out == null) {
                        out = ep;
                    } else if (ep.getDirection() == UsbConstants.USB_DIR_IN && in == null) {
                        in = ep;
                    }
                }
            }
            if (out != null && in != null) {
                chosenIf = uif;
                foundOut = out;
                foundIn = in;
                break;
            }
        }

        if (chosenIf == null || foundOut == null || foundIn == null) {
            return false;
        }

        UsbDeviceConnection conn = null;
        try {
            conn = usbManager.openDevice(dev);
            if (conn == null) {
                return false;
            }
            if (!conn.claimInterface(chosenIf, true)) {
                conn.close();
                return false;
            }
        } catch (Throwable t) {
            if (conn != null) {
                try {
                    conn.close();
                } catch (Throwable ignored) {
                }
            }
            return false;
        }

        synchronized (connLock) {
            disconnectLocked();
            activeDevice = dev;
            connection = conn;
            claimedInterface = chosenIf;
            epOut = foundOut;
            epIn = foundIn;
            if (isAoa) {
                touchAoaMark(true);
            }
            statusText = String.format(Locale.US, "%s 연결 (%04x:%04x)",
                    isAoa ? "USB AOA" : "USB Bulk", dev.getVendorId(), dev.getProductId());
            startRxLoopLocked(conn, foundIn);
        }
        Log.i(TAG, statusText);
        return true;
    }

    private void startRxLoopLocked(final UsbDeviceConnection conn, final UsbEndpoint inEp) {
        Thread t = new Thread(new Runnable() {
            @Override
            public void run() {
                runRxLoop(conn, inEp);
            }
        }, "casper-hud-usb-rx");
        t.setDaemon(true);
        t.setPriority(Thread.NORM_PRIORITY - 1);
        rxThread = t;
        t.start();
    }

    private void runRxLoop(UsbDeviceConnection conn, UsbEndpoint inEp) {
        byte[] readBuf = new byte[4096];
        byte[] accum = new byte[8192];
        int accumLen = 0;

        while (!closed) {
            synchronized (connLock) {
                if (connection != conn) {
                    break;
                }
            }
            int n;
            try {
                n = conn.bulkTransfer(inEp, readBuf, readBuf.length, 500);
            } catch (Throwable t) {
                break;
            }
            if (n < 0) {
                continue;
            }
            if (n == 0) {
                continue;
            }
            if (accumLen + n > accum.length) {
                accumLen = 0;
            }
            System.arraycopy(readBuf, 0, accum, accumLen, n);
            accumLen += n;
            accumLen = consumeFrames(accum, accumLen);
        }
    }

    private int consumeFrames(byte[] buf, int len) {
        int pos = 0;
        while (pos + HEADER_SIZE <= len) {
            if (buf[pos] != MAGIC_0 || buf[pos + 1] != MAGIC_1 || buf[pos + 2] != MAGIC_2 || buf[pos + 3] != MAGIC_3) {
                pos++;
                continue;
            }
            byte type = buf[pos + 4];
            int plen = ((buf[pos + 5] & 0xFF) << 24)
                    | ((buf[pos + 6] & 0xFF) << 16)
                    | ((buf[pos + 7] & 0xFF) << 8)
                    | (buf[pos + 8] & 0xFF);
            if (plen < 0 || plen > MAX_PAYLOAD_BYTES) {
                pos += 4;
                continue;
            }
            if (pos + HEADER_SIZE + plen > len) {
                break;
            }
            String json = new String(buf, pos + HEADER_SIZE, plen, UTF8);
            handleIncomingFrame(type, json);
            pos += HEADER_SIZE + plen;
        }
        int remain = len - pos;
        if (remain > 0 && pos > 0) {
            System.arraycopy(buf, pos, buf, 0, remain);
        }
        return remain;
    }

    private void handleIncomingFrame(byte type, String json) {
        if (type == TYPE_MEDIA_ACK) {
            synchronized (ackLock) {
                pendingMediaAck = json;
                ackLock.notifyAll();
            }
        } else if (type == TYPE_CAMERA_ACK) {
            parseCameraAck(json);
        }
    }

    private boolean ensureDebugTcpConnected(String hostPort, boolean forceNow) {
        synchronized (connLock) {
            if (debugSocket != null && debugOut != null && !debugSocket.isClosed()) {
                return true;
            }
        }
        long now = SystemClock.elapsedRealtime();
        if (!forceNow && (now - lastConnectAttemptMs) < 1500L) {
            return false;
        }
        lastConnectAttemptMs = now;
        int colon = hostPort.lastIndexOf(':');
        if (colon <= 0) {
            return false;
        }
        String host = hostPort.substring(0, colon).trim();
        int port;
        try {
            port = Integer.parseInt(hostPort.substring(colon + 1).trim());
        } catch (Throwable ignored) {
            return false;
        }
        Socket s = new Socket();
        try {
            s.connect(new InetSocketAddress(host, port), 1500);
            s.setTcpNoDelay(true);
            s.setSoTimeout(500);
            final OutputStream os = s.getOutputStream();
            final InputStream is = s.getInputStream();
            synchronized (connLock) {
                closeDebugTcpLocked();
                debugSocket = s;
                debugOut = os;
                debugIn = is;
                statusText = "CHUD 직결(검증) " + hostPort;
                final Socket rxSock = s;
                Thread t = new Thread(new Runnable() {
                    @Override
                    public void run() {
                        runDebugRxLoop(rxSock, is);
                    }
                }, "casper-hud-chud-rx");
                t.setDaemon(true);
                debugRxThread = t;
                t.start();
            }
            Log.i(TAG, statusText);
            return true;
        } catch (Throwable t) {
            try {
                s.close();
            } catch (Throwable ignored) {
            }
            statusText = "CHUD(검증) 연결 실패: " + hostPort;
            return false;
        }
    }

    private void runDebugRxLoop(Socket sock, InputStream is) {
        byte[] readBuf = new byte[4096];
        byte[] accum = new byte[8192];
        int accumLen = 0;
        while (!closed) {
            synchronized (connLock) {
                if (debugSocket != sock || sock.isClosed()) {
                    break;
                }
            }
            int n;
            try {
                n = is.read(readBuf);
            } catch (java.net.SocketTimeoutException ste) {
                continue;
            } catch (Throwable t) {
                break;
            }
            if (n < 0) {
                break;
            }
            if (n == 0) {
                continue;
            }
            if (accumLen + n > accum.length) {
                accumLen = 0;
            }
            System.arraycopy(readBuf, 0, accum, accumLen, n);
            accumLen += n;
            accumLen = consumeFrames(accum, accumLen);
        }
        synchronized (connLock) {
            if (debugSocket == sock) {
                closeDebugTcpLocked();
            }
        }
    }

    private void closeDebugTcpLocked() {
        if (debugSocket != null) {
            try {
                debugSocket.close();
            } catch (Throwable ignored) {
            }
        }
        debugSocket = null;
        debugOut = null;
        debugIn = null;
        if (debugRxThread != null) {
            debugRxThread.interrupt();
            debugRxThread = null;
        }
    }

    private void parseCameraAck(String json) {
        try {
            long now = SystemClock.elapsedRealtime();
            lastCamAck.seq = extractJsonInt(json, "\"seq\":", lastCamAck.seq);
            lastCamAck.fmt = extractJsonInt(json, "\"fmt\":", lastCamAck.fmt);
            lastCamAck.rxBytes = extractJsonInt(json, "\"rx_bytes\":", lastCamAck.rxBytes);
            lastCamAck.decodeMs = extractJsonFloat(json, "\"decode_ms\":", lastCamAck.decodeMs);
            lastCamAck.fps = extractJsonFloat(json, "\"fps\":", lastCamAck.fps);
            lastCamAck.kbps = extractJsonFloat(json, "\"kbps\":", lastCamAck.kbps);
            long sentMs = extractJsonLong(json, "\"sent_ms\":", 0L);
            if (sentMs > 0L && now >= sentMs && (now - sentMs) < 10000L) {
                lastCamAck.rttMs = now - sentMs;
            }
            lastCamAck.receivedAtMs = now;
        } catch (Throwable ignored) {
        }
    }

    boolean sendJsonFrame(byte type, String json, int timeoutMs) {
        if (json == null) {
            return false;
        }
        return sendRawFrame(type, json.getBytes(UTF8), timeoutMs);
    }

    boolean sendRawFrame(byte type, byte[] payload, int timeoutMs) {
        byte[] frame = encodeFrame(type, payload);
        return sendPreFramed(frame, frame.length, timeoutMs);
    }

    /**
     * Zero-copy send of a pre-framed CHUD packet ([9B header][payload]) with zero allocation.
     */
    boolean sendPreFramed(byte[] frame, int totalLen, int timeoutMs) {
        if (frame == null || totalLen < HEADER_SIZE || !ensureConnected(false)) {
            return false;
        }
        OutputStream dbgOs;
        UsbDeviceConnection conn;
        UsbEndpoint outEp;
        synchronized (connLock) {
            dbgOs = debugOut;
            conn = connection;
            outEp = epOut;
        }
        if (dbgOs != null) {
            synchronized (txLock) {
                try {
                    dbgOs.write(frame, 0, totalLen);
                    dbgOs.flush();
                    return true;
                } catch (Throwable t) {
                    synchronized (connLock) {
                        closeDebugTcpLocked();
                    }
                    statusText = "CHUD(검증) 송신 오류";
                    return false;
                }
            }
        }
        if (conn == null || outEp == null) {
            return false;
        }
        synchronized (txLock) {
            int offset = 0;
            while (offset < totalLen) {
                int chunk = Math.min(CHUNK_SIZE, totalLen - offset);
                int written;
                if (offset == 0 && chunk == totalLen) {
                    written = conn.bulkTransfer(outEp, frame, totalLen, timeoutMs);
                } else {
                    byte[] slice = new byte[chunk];
                    System.arraycopy(frame, offset, slice, 0, chunk);
                    written = conn.bulkTransfer(outEp, slice, chunk, timeoutMs);
                }
                if (written <= 0) {
                    Log.w(TAG, "USB bulkTransfer failed written=" + written);
                    disconnect("USB 송신 오류 (재연결 대기)");
                    return false;
                }
                offset += written;
            }
        }
        touchAoaMark(false);
        return true;
    }

    String sendMediaAndWaitAck(String json, long waitMs) {
        synchronized (ackLock) {
            pendingMediaAck = null;
        }
        if (!sendJsonFrame(TYPE_MEDIA, json, 1500)) {
            return null;
        }
        long deadline = SystemClock.elapsedRealtime() + waitMs;
        synchronized (ackLock) {
            while (pendingMediaAck == null) {
                long rem = deadline - SystemClock.elapsedRealtime();
                if (rem <= 0L) {
                    break;
                }
                try {
                    ackLock.wait(rem);
                } catch (InterruptedException ignored) {
                    break;
                }
            }
            return pendingMediaAck;
        }
    }

    boolean sendCameraFrame(int format, int width, int height, int seq, long sentElapsedMs, byte[] data, int offset, int length) {
        byte[] payload = encodeCameraPayload(format, width, height, seq, sentElapsedMs, data, offset, length);
        return sendRawFrame(TYPE_CAMERA, payload, 350);
    }

    void onDeviceDetached(UsbDevice dev) {
        synchronized (connLock) {
            if (activeDevice != null && (dev == null || activeDevice.getDeviceId() == dev.getDeviceId())) {
                disconnectLocked();
                statusText = "USB 분리됨";
            }
        }
    }

    void disconnect(String reason) {
        synchronized (connLock) {
            disconnectLocked();
            if (reason != null) {
                statusText = reason;
            }
        }
    }

    private void disconnectLocked() {
        closeDebugTcpLocked();
        if (connection != null) {
            try {
                if (claimedInterface != null) {
                    connection.releaseInterface(claimedInterface);
                }
            } catch (Throwable ignored) {
            }
            try {
                connection.close();
            } catch (Throwable ignored) {
            }
        }
        connection = null;
        claimedInterface = null;
        epOut = null;
        epIn = null;
        activeDevice = null;
        if (rxThread != null) {
            rxThread.interrupt();
            rxThread = null;
        }
        clearAoaMark();
    }

    void close() {
        closed = true;
        disconnect("종료됨");
    }

    private void touchAoaMark(boolean force) {
        long now = SystemClock.elapsedRealtime();
        if (!force && (now - lastMarkTouchMs) < 5000L) {
            return;
        }
        lastMarkTouchMs = now;
        try {
            File dir = appCtx.getFilesDir();
            dir.setExecutable(true, false);
            File mark = new File(dir, AOA_MARK_FILE);
            FileOutputStream fos = new FileOutputStream(mark, false);
            try {
                fos.write((AOA_MODEL + " " + System.currentTimeMillis() + "\n").getBytes(UTF8));
            } finally {
                try {
                    fos.close();
                } catch (Throwable ignored) {
                }
            }
            mark.setReadable(true, false);
        } catch (Throwable ignored) {
        }
    }

    private void clearAoaMark() {
        try {
            File mark = new File(appCtx.getFilesDir(), AOA_MARK_FILE);
            if (mark.exists()) {
                mark.delete();
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Diagnostic USB scanner (UsbManager + /sys/bus/usb/devices) equivalent to `lsusb`.
     */
    String inspectUsbDevices() {
        StringBuilder sb = new StringBuilder(512);
        sb.append("[UsbManager]\n");
        boolean foundSamsung = false;
        boolean foundAoa = false;
        if (usbManager == null) {
            sb.append("  UsbManager unavailable\n");
        } else {
            try {
                HashMap<String, UsbDevice> map = usbManager.getDeviceList();
                if (map == null || map.isEmpty()) {
                    sb.append("  (장치 없음)\n");
                } else {
                    for (Map.Entry<String, UsbDevice> e : map.entrySet()) {
                        UsbDevice d = e.getValue();
                        int vid = d.getVendorId();
                        int pid = d.getProductId();
                        String tag = "";
                        if (vid == VID_SAMSUNG) {
                            foundSamsung = true;
                            tag = " [SAMSUNG 04e8]";
                        } else if (vid == VID_GOOGLE_AOA && pid >= PID_AOA_MIN && pid <= PID_AOA_MAX) {
                            foundAoa = true;
                            tag = " [AOA 18d1]";
                        } else if (vid == VID_APPLE) {
                            tag = " [APPLE]";
                        }
                        sb.append(String.format(Locale.US, "  %s  %04x:%04x if=%d perm=%s%s\n",
                                d.getDeviceName(), vid, pid, d.getInterfaceCount(),
                                usbManager.hasPermission(d) ? "OK" : "NO", tag));
                    }
                }
            } catch (Throwable t) {
                sb.append("  error: ").append(t.getClass().getSimpleName()).append('\n');
            }
        }

        sb.append("[sysfs /sys/bus/usb/devices]\n");
        try {
            File root = new File("/sys/bus/usb/devices");
            File[] nodes = root.listFiles();
            int count = 0;
            if (nodes != null) {
                for (int i = 0; i < nodes.length; i++) {
                    File dir = nodes[i];
                    File vf = new File(dir, "idVendor");
                    File pf = new File(dir, "idProduct");
                    if (!vf.isFile() || !pf.isFile()) {
                        continue;
                    }
                    String v = readOneLine(vf);
                    String p = readOneLine(pf);
                    if (v.length() == 0) {
                        continue;
                    }
                    if ("04e8".equalsIgnoreCase(v)) {
                        foundSamsung = true;
                    }
                    if ("18d1".equalsIgnoreCase(v) && p.toLowerCase(Locale.US).startsWith("2d0")) {
                        foundAoa = true;
                    }
                    String mfg = readOneLine(new File(dir, "manufacturer"));
                    String prod = readOneLine(new File(dir, "product"));
                    sb.append("  ").append(dir.getName()).append("  ").append(v).append(':').append(p);
                    if (mfg.length() > 0 || prod.length() > 0) {
                        sb.append(" (").append(mfg).append(' ').append(prod).append(')');
                    }
                    sb.append('\n');
                    count++;
                }
            }
            if (count == 0) {
                sb.append("  (읽기 불가 또는 장치 없음)\n");
            }
        } catch (Throwable t) {
            sb.append("  sysfs err: ").append(t.getClass().getSimpleName()).append('\n');
        }

        sb.append("요약: 삼성(04e8)=").append(foundSamsung ? "인식됨" : "없음")
                .append(" · AOA(18d1)=").append(foundAoa ? "인식됨" : "없음")
                .append(" · 상태=").append(statusText);
        return sb.toString();
    }

    private static String readOneLine(File f) {
        if (f == null || !f.canRead()) {
            return "";
        }
        BufferedReader br = null;
        try {
            br = new BufferedReader(new FileReader(f));
            String s = br.readLine();
            return s != null ? s.trim() : "";
        } catch (Throwable ignored) {
            return "";
        } finally {
            if (br != null) {
                try {
                    br.close();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static int extractJsonInt(String json, String key, int def) {
        int idx = json.indexOf(key);
        if (idx < 0) return def;
        int s = idx + key.length();
        int e = s;
        while (e < json.length()) {
            char c = json.charAt(e);
            if ((c >= '0' && c <= '9') || c == '-') {
                e++;
            } else {
                break;
            }
        }
        try {
            return Integer.parseInt(json.substring(s, e));
        } catch (Throwable ignored) {
            return def;
        }
    }

    private static long extractJsonLong(String json, String key, long def) {
        int idx = json.indexOf(key);
        if (idx < 0) return def;
        int s = idx + key.length();
        int e = s;
        while (e < json.length()) {
            char c = json.charAt(e);
            if ((c >= '0' && c <= '9') || c == '-') {
                e++;
            } else {
                break;
            }
        }
        try {
            return Long.parseLong(json.substring(s, e));
        } catch (Throwable ignored) {
            return def;
        }
    }

    private static float extractJsonFloat(String json, String key, float def) {
        int idx = json.indexOf(key);
        if (idx < 0) return def;
        int s = idx + key.length();
        int e = s;
        while (e < json.length()) {
            char c = json.charAt(e);
            if ((c >= '0' && c <= '9') || c == '-' || c == '.') {
                e++;
            } else {
                break;
            }
        }
        try {
            return Float.parseFloat(json.substring(s, e));
        } catch (Throwable ignored) {
            return def;
        }
    }
}
