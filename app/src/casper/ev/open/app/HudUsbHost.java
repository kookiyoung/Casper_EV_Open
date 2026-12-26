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
import android.os.Build;
import android.os.IBinder;
import android.os.Parcel;
import android.os.Process;
import android.os.SystemClock;
import android.util.Base64;
import android.util.Log;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.lang.reflect.Method;
import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;

/**
 * Unidirectional non-AOA USB Host transport for Gen5W -> Rooted Galaxy S9 HUD.
 * - Completely avoids Android Open Accessory (18d1:2d00..2d05) so Wireless Android Auto
 *   on the main phone is never disturbed.
 * - Zero network sockets (no TCP/UDP/HTTP/RNDIS).
 * - Selects CDC-ACM Data (0x0A) Bulk OUT first (configuring companion CDC COMM 0x02),
 *   or a dedicated non-ADB / non-MTP Vendor-Specific (0xFF) Bulk OUT interface.
 * - Sends fire-and-forget L2 frames:
 *     [SYNC 2B: 0xAA 0x55] [TYPE 1B] [LENGTH 2B: uint16 LE] [PAYLOAD N] [CRC16 2B: uint16 LE]
 *   CRC-16/CCITT-FALSE (poly 0x1021, init 0xFFFF) over [TYPE, LENGTH_LO, LENGTH_HI, PAYLOAD...].
 * - Fault tolerance: bulkTransfer timeout 500ms; only releases/closes after 5 consecutive errors,
 *   then waits 1 second before automatic reopen.
 *
 * Strictly Android 4.4.2 (API 19) / Java 7-8 compatible.
 */
final class HudUsbHost {

    static final String TAG = "CasperHUD-USB";
    static final String EMU_BRIDGE_TAG = "CasperHUD-EMU-L2";
    static final String EMU_BRIDGE_MARK = "emu-bridge.on";
    private static final int EMU_LOG_CHUNK_CHARS = 2400;
    private static final boolean IS_EMULATOR = detectEmulator();
    private static final AtomicInteger emuFrameSeq = new AtomicInteger(0);
    static final String ACTION_USB_PERMISSION = "casper.ev.open.app.HUD_USB_PERMISSION";
    static final String AOA_MARK_FILE = "hud-usb-aoa.mark";

    static final int VID_SAMSUNG = 0x04E8;
    static final int VID_TELEMATICS_MODEM = 0x1D74;
    static final int VID_GOOGLE_AOA = 0x18D1;
    static final int PID_AOA_MIN = 0x2D00;
    static final int PID_AOA_MAX = 0x2D05;
    static final int VID_APPLE = 0x05AC;

    // Dedicated S9 HUD pure-ACM custom serial gadget target
    static final int TARGET_VID = 0x1D6B;
    static final int TARGET_PID = 0x0104;
    static final String TARGET_VID_PID = "1d6b:0104";
    static final String TARGET_PRODUCT_NAME = "S9-HUD-ACM";
    static final String LEGACY_TARGET_PRODUCT_NAME = "Casper-S9-HUD";

    // USB permission resolution path markers (for logs & live monitor)
    static final String PERM_PATH_NONE = "NONE";
    static final String PERM_PATH_ALREADY = "ALREADY";
    static final String PERM_PATH_AUTO_GRANT = "AUTO_GRANT";
    static final String PERM_PATH_ROOT_CHMOD = "ROOT_CHMOD";
    static final String PERM_PATH_FALLBACK_POPUP = "FALLBACK_POPUP";

    private static final Pattern USB_DEV_NODE_PATTERN = Pattern.compile("^/dev/bus/usb/[0-9]+/[0-9]+$");
    private static final long ROOT_CHMOD_TIMEOUT_MS = 1500L;

    static boolean isTargetProductName(String prod) {
        return prod != null
                && (TARGET_PRODUCT_NAME.equalsIgnoreCase(prod)
                        || LEGACY_TARGET_PRODUCT_NAME.equalsIgnoreCase(prod));
    }

    // Scan ID match gate states
    static final int ID_MATCH_NONE = 0;
    static final int ID_MATCH_MISMATCH = 1;
    static final int ID_MATCH_OK = 2;

    // Unidirectional L2 frame protocol constants
    static final byte L2_SYNC_0 = (byte) 0xAA;
    static final byte L2_SYNC_1 = (byte) 0x55;
    static final byte L2_TYPE_HUD_JSON = 0x01;
    static final byte L2_TYPE_MEDIA_JSON = 0x02;
    static final int L2_HEADER_SIZE = 5;
    static final int L2_TRAILER_SIZE = 2;
    static final int L2_MAX_PAYLOAD = 65535;

    // Transfer & recovery parameters
    static final int BULK_TIMEOUT_MS = 500;
    static final int MAX_CONSECUTIVE_ERRORS = 5;
    static final long REOPEN_DELAY_MS = 1000L;
    static final long MAX_BACKOFF_DELAY_MS = 4000L;
    private static final int CHUNK_SIZE = 16384;

    // CDC-ACM control requests (USB CDC PSTN)
    private static final int CDC_SET_LINE_CODING = 0x20;
    private static final int CDC_SET_CONTROL_LINE_STATE = 0x22;
    private static final int CDC_REQ_TYPE_OUT_CLASS_IF = 0x21;

    // Legacy compile-time camera constants preserved so CameraLabActivity compiles untouched (camera work on hold)
    static final int HEADER_SIZE = 9;
    static final byte TYPE_TELEMETRY = 0x01;
    static final byte TYPE_MEDIA = 0x02;
    static final byte TYPE_MEDIA_ACK = 0x03;
    static final byte TYPE_CAMERA = 0x04;
    static final byte TYPE_CAMERA_ACK = 0x05;
    static final int CAM_FMT_JPEG = 1;
    static final int CAM_FMT_NV21 = 2;
    static final int CAM_FMT_RGB565 = 3;
    static final int CAM_HEADER_SIZE = 17;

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

    private UsbDevice activeDevice;
    private UsbDeviceConnection connection;
    private UsbInterface claimedDataIf;
    private UsbInterface claimedCtrlIf;
    private UsbEndpoint epOut;

    private volatile boolean closed = false;
    private volatile boolean hudModeEnabled = true;
    private volatile boolean idMatchRequired = true;
    private volatile int idMatchState = ID_MATCH_NONE;
    private volatile String detectedDeviceSummary = "(연결 안 됨)";
    private volatile String connectedProductName = "";
    private volatile String statusText = "연결 안 됨 (S9 미감지 · 1d74 차단)";
    private volatile String connectedVidPid = "";
    private volatile String selectedEndpointInfo = "";
    private volatile String lastPermPath = PERM_PATH_NONE;
    private volatile String lastPermDetail = "";
    private volatile int consecutiveErrors = 0;
    private volatile int consecutiveDisconnectCycles = 0;
    private volatile int lastPermRequestedDeviceId = -1;
    private volatile long totalTxCount = 0L;
    private volatile long totalTxErrors = 0L;
    private volatile long lastConnectAttemptMs = 0L;
    private volatile long reconnectNotBeforeMs = 0L;
    private volatile long lastEmuMarkCheckMs = 0L;
    private volatile boolean emuBridgeActive = false;

    private final CameraAckSnapshot emptyCamAck = new CameraAckSnapshot();

    private static boolean detectEmulator() {
        String fp = Build.FINGERPRINT != null ? Build.FINGERPRINT.toLowerCase(Locale.US) : "";
        String model = Build.MODEL != null ? Build.MODEL.toLowerCase(Locale.US) : "";
        String hw = Build.HARDWARE != null ? Build.HARDWARE.toLowerCase(Locale.US) : "";
        String prod = Build.PRODUCT != null ? Build.PRODUCT.toLowerCase(Locale.US) : "";
        return fp.contains("generic") || fp.contains("emulator")
                || model.contains("sdk_phone") || model.contains("emulator")
                || hw.contains("ranchu") || hw.contains("goldfish")
                || prod.contains("sdk_phone") || prod.contains("generic");
    }

    private boolean isEmuBridgeEnabled() {
        if (!IS_EMULATOR) {
            return false;
        }
        long now = SystemClock.elapsedRealtime();
        if ((now - lastEmuMarkCheckMs) >= 1000L) {
            lastEmuMarkCheckMs = now;
            try {
                emuBridgeActive = new File(appCtx.getFilesDir(), EMU_BRIDGE_MARK).isFile();
            } catch (Throwable ignored) {
                emuBridgeActive = false;
            }
        }
        return emuBridgeActive;
    }

    private boolean emitEmuBridgeFrame(byte[] frame) {
        try {
            String b64 = Base64.encodeToString(frame, Base64.NO_WRAP);
            int id = emuFrameSeq.incrementAndGet();
            int len = b64.length();
            int total = Math.max(1, (len + EMU_LOG_CHUNK_CHARS - 1) / EMU_LOG_CHUNK_CHARS);
            for (int idx = 0; idx < total; idx++) {
                int start = idx * EMU_LOG_CHUNK_CHARS;
                int end = Math.min(len, start + EMU_LOG_CHUNK_CHARS);
                Log.d(EMU_BRIDGE_TAG, "F:" + id + ":" + idx + "/" + total + ":" + b64.substring(start, end));
            }
            synchronized (connLock) {
                connectedVidPid = "EMU->COM";
                selectedEndpointInfo = "L2 원시 프레임 중계";
                statusText = "에뮬레이터->S9 USB 중계 중";
                consecutiveErrors = 0;
                consecutiveDisconnectCycles = 0;
                totalTxCount++;
            }
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "EMU bridge emit failed: " + t.getClass().getSimpleName());
            return false;
        }
    }

    HudUsbHost(Context ctx) {
        this.appCtx = ctx.getApplicationContext();
        UsbManager mgr = null;
        try {
            mgr = (UsbManager) appCtx.getSystemService(Context.USB_SERVICE);
        } catch (Throwable ignored) {
        }
        this.usbManager = mgr;
        // Clean up any leftover AOA marker from earlier builds
        clearAoaMark();
    }

    boolean isConnected() {
        if (!hudModeEnabled) {
            return false;
        }
        synchronized (connLock) {
            if (connection != null && epOut != null) {
                return true;
            }
        }
        return isEmuBridgeEnabled();
    }

    String getStatusText() {
        return statusText;
    }

    String getConnectedVidPid() {
        return connectedVidPid;
    }

    String getSelectedEndpointInfo() {
        return selectedEndpointInfo;
    }

    String getLastPermPath() {
        return lastPermPath;
    }

    String getLastPermDetail() {
        return lastPermDetail;
    }

    int getConsecutiveErrors() {
        return consecutiveErrors;
    }

    long getTotalTxCount() {
        return totalTxCount;
    }

    long getTotalTxErrors() {
        return totalTxErrors;
    }

    boolean isIdMatchRequired() {
        return idMatchRequired;
    }

    boolean isHudModeEnabled() {
        return hudModeEnabled;
    }

    void setHudModeEnabled(boolean enabled) {
        boolean prev = this.hudModeEnabled;
        this.hudModeEnabled = enabled;
        if (!enabled) {
            synchronized (connLock) {
                disconnectLocked();
                connectedVidPid = "";
                connectedProductName = "";
                selectedEndpointInfo = "";
                idMatchState = ID_MATCH_NONE;
                consecutiveErrors = 0;
                consecutiveDisconnectCycles = 0;
                reconnectNotBeforeMs = 0L;
                detectedDeviceSummary = "(HUD 모드 OFF)";
                statusText = "HUD 모드 OFF (USB 필터 미적용 · 송신 중지)";
            }
        } else if (!prev) {
            synchronized (connLock) {
                reconnectNotBeforeMs = 0L;
                consecutiveDisconnectCycles = 0;
                if (connection == null) {
                    detectedDeviceSummary = "(연결 안 됨)";
                    statusText = "연결 안 됨 (S9 미감지 · 1d74 차단)";
                }
            }
        }
    }

    void setIdMatchRequired(boolean required) {
        this.idMatchRequired = required;
        if (required) {
            synchronized (connLock) {
                if (connection != null && !isCurrentConnectionMatchedLocked()) {
                    disconnectLocked();
                    idMatchState = ID_MATCH_MISMATCH;
                    selectedEndpointInfo = "송신 차단";
                    statusText = "스캔 ID 불일치 - 송신 차단됨";
                }
            }
        }
    }

    private boolean isCurrentConnectionMatchedLocked() {
        return isTargetPureAcm(activeDevice)
                && isTargetProductName(connectedProductName);
    }

    int getIdMatchState() {
        return idMatchState;
    }

    String getDetectedDeviceSummary() {
        return detectedDeviceSummary;
    }

    String getTargetIdSummary() {
        return TARGET_VID_PID + " · " + TARGET_PRODUCT_NAME;
    }

    CameraAckSnapshot getLastCameraAck() {
        return emptyCamAck;
    }

    private static final int[] CRC16_TABLE = buildCrc16Table();

    private static int[] buildCrc16Table() {
        int[] tbl = new int[256];
        for (int i = 0; i < 256; i++) {
            int c = i << 8;
            for (int bit = 0; bit < 8; bit++) {
                if ((c & 0x8000) != 0) {
                    c = ((c << 1) ^ 0x1021) & 0xFFFF;
                } else {
                    c = (c << 1) & 0xFFFF;
                }
            }
            tbl[i] = c & 0xFFFF;
        }
        return tbl;
    }

    /**
     * CRC-16/CCITT-FALSE: poly=0x1021, init=0xFFFF, MSB-first, no reflect, no final XOR.
     */
    static int crc16CcittFalse(byte[] data, int offset, int length) {
        int crc = 0xFFFF;
        int end = offset + length;
        for (int i = offset; i < end; i++) {
            crc = ((crc << 8) ^ CRC16_TABLE[((crc >>> 8) ^ (data[i] & 0xFF)) & 0xFF]) & 0xFFFF;
        }
        return crc & 0xFFFF;
    }

    /**
     * Encodes a unidirectional L2 frame:
     *   [0xAA][0x55][TYPE 1B][LEN_LO 1B][LEN_HI 1B][PAYLOAD N][CRC_LO 1B][CRC_HI 1B]
     * CRC is computed over [TYPE, LEN_LO, LEN_HI, PAYLOAD...].
     */
    static byte[] encodeL2Frame(byte type, byte[] payload) {
        int len = payload != null ? payload.length : 0;
        if (len > L2_MAX_PAYLOAD) {
            return null;
        }
        byte[] out = new byte[L2_HEADER_SIZE + len + L2_TRAILER_SIZE];
        out[0] = L2_SYNC_0;
        out[1] = L2_SYNC_1;
        out[2] = type;
        out[3] = (byte) (len & 0xFF);
        out[4] = (byte) ((len >>> 8) & 0xFF);
        if (len > 0) {
            System.arraycopy(payload, 0, out, L2_HEADER_SIZE, len);
        }
        int crc = crc16CcittFalse(out, 2, 3 + len);
        out[L2_HEADER_SIZE + len] = (byte) (crc & 0xFF);
        out[L2_HEADER_SIZE + len + 1] = (byte) ((crc >>> 8) & 0xFF);
        return out;
    }

    // Legacy no-op header helpers preserved for CameraLabActivity compile compatibility
    static void writeFrameHeader(byte[] out, byte type, int payloadLen) {
        if (out == null || out.length < HEADER_SIZE) {
            return;
        }
        out[0] = 0x43;
        out[1] = 0x48;
        out[2] = 0x55;
        out[3] = 0x44;
        out[4] = type;
        out[5] = (byte) ((payloadLen >>> 24) & 0xFF);
        out[6] = (byte) ((payloadLen >>> 16) & 0xFF);
        out[7] = (byte) ((payloadLen >>> 8) & 0xFF);
        out[8] = (byte) (payloadLen & 0xFF);
    }

    static void writeCameraHeader(byte[] out, int offset, int format, int width, int height, int seq, long sentElapsedMs) {
        if (out == null || offset + CAM_HEADER_SIZE > out.length) {
            return;
        }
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

    // Camera USB streaming intentionally disabled (on hold during L2 HUD migration)
    boolean sendCameraFrame(int format, int width, int height, int seq, long sentElapsedMs, byte[] data, int offset, int length) {
        return false;
    }

    boolean sendPreFramed(byte[] frame, int totalLen, int timeoutMs) {
        return false;
    }

    private static boolean isBlacklistedDevice(UsbDevice dev) {
        if (dev == null) {
            return true;
        }
        int vid = dev.getVendorId();
        int pid = dev.getProductId();
        // Hard-block Casper EV built-in telematics modem (1d74:*), Apple CarPlay, and all Google (18d1:*) devices
        if (vid == VID_TELEMATICS_MODEM || vid == VID_APPLE || vid == VID_GOOGLE_AOA) {
            return true;
        }
        return false;
    }

    static boolean isTargetPureAcm(UsbDevice dev) {
        return dev != null
                && dev.getVendorId() == TARGET_VID
                && dev.getProductId() == TARGET_PID;
    }

    boolean isWhitelistedS9(UsbDevice dev) {
        if (isBlacklistedDevice(dev)) {
            return false;
        }
        return isTargetPureAcm(dev) || dev.getVendorId() == VID_SAMSUNG;
    }

    boolean isAnyWhitelistedS9Attached() {
        if (usbManager == null) {
            return false;
        }
        try {
            return findCandidateDevice() != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isAdbInterface(UsbInterface uif) {
        return uif.getInterfaceClass() == UsbConstants.USB_CLASS_VENDOR_SPEC
                && uif.getInterfaceSubclass() == 0x42
                && uif.getInterfaceProtocol() == 0x01;
    }

    private static boolean isMtpInterface(UsbInterface uif) {
        int cls = uif.getInterfaceClass();
        int sub = uif.getInterfaceSubclass();
        int proto = uif.getInterfaceProtocol();
        return cls == UsbConstants.USB_CLASS_STILL_IMAGE
                || (cls == UsbConstants.USB_CLASS_VENDOR_SPEC && sub == 0xFF && proto == 0x00);
    }

    private static boolean isSamsungConnGadget(UsbDevice dev, UsbInterface uif) {
        return dev != null
                && dev.getVendorId() == VID_SAMSUNG
                && uif.getInterfaceClass() == UsbConstants.USB_CLASS_VENDOR_SPEC
                && (uif.getInterfaceSubclass() == 0xFF || uif.getInterfaceSubclass() == 0x42);
    }

    private static UsbEndpoint findBulkOut(UsbInterface uif) {
        if (uif == null) {
            return null;
        }
        for (int e = 0; e < uif.getEndpointCount(); e++) {
            UsbEndpoint ep = uif.getEndpoint(e);
            if (ep != null
                    && ep.getType() == UsbConstants.USB_ENDPOINT_XFER_BULK
                    && ep.getDirection() == UsbConstants.USB_DIR_OUT) {
                return ep;
            }
        }
        return null;
    }

    private static final class InterfaceSelection {
        final UsbInterface dataIf;
        final UsbInterface ctrlIf;
        final UsbEndpoint outEp;
        final boolean isCdc;

        InterfaceSelection(UsbInterface dataIf, UsbInterface ctrlIf, UsbEndpoint outEp, boolean isCdc) {
            this.dataIf = dataIf;
            this.ctrlIf = ctrlIf;
            this.outEp = outEp;
            this.isCdc = isCdc;
        }
    }

    private static InterfaceSelection selectNonAoaInterface(UsbDevice dev) {
        if (dev == null) {
            return null;
        }
        int ifCount = dev.getInterfaceCount();
        UsbInterface cdcDataIf = null;
        UsbEndpoint cdcOutEp = null;
        UsbInterface cdcCtrlIf = null;
        UsbInterface vendorIf = null;
        UsbEndpoint vendorOutEp = null;

        for (int i = 0; i < ifCount; i++) {
            UsbInterface uif = dev.getInterface(i);
            if (uif == null) {
                continue;
            }
            int cls = uif.getInterfaceClass();
            if (cls == UsbConstants.USB_CLASS_COMM && cdcCtrlIf == null) {
                cdcCtrlIf = uif;
            } else if (cls == UsbConstants.USB_CLASS_CDC_DATA && cdcDataIf == null) {
                UsbEndpoint out = findBulkOut(uif);
                if (out != null) {
                    cdcDataIf = uif;
                    cdcOutEp = out;
                }
            } else if (cls == UsbConstants.USB_CLASS_VENDOR_SPEC && vendorIf == null) {
                if (!isAdbInterface(uif) && !isMtpInterface(uif) && !isSamsungConnGadget(dev, uif)) {
                    UsbEndpoint out = findBulkOut(uif);
                    if (out != null) {
                        vendorIf = uif;
                        vendorOutEp = out;
                    }
                }
            }
        }

        if (cdcDataIf != null && cdcOutEp != null) {
            return new InterfaceSelection(cdcDataIf, cdcCtrlIf, cdcOutEp, true);
        }
        if (vendorIf != null && vendorOutEp != null) {
            return new InterfaceSelection(vendorIf, null, vendorOutEp, false);
        }
        return null;
    }

    private UsbDevice findCandidateDevice() {
        HashMap<String, UsbDevice> list = usbManager.getDeviceList();
        if (list == null || list.isEmpty()) {
            return null;
        }
        UsbDevice pureAcmCandidate = null;
        UsbDevice samsungCandidate = null;
        for (UsbDevice dev : list.values()) {
            if (!isWhitelistedS9(dev)) {
                continue;
            }
            if (isTargetPureAcm(dev)) {
                if (pureAcmCandidate == null || selectNonAoaInterface(dev) != null) {
                    pureAcmCandidate = dev;
                }
            } else if (dev.getVendorId() == VID_SAMSUNG) {
                if (samsungCandidate == null) {
                    samsungCandidate = dev;
                } else if (selectNonAoaInterface(samsungCandidate) == null && selectNonAoaInterface(dev) != null) {
                    samsungCandidate = dev;
                }
            }
        }
        return pureAcmCandidate != null ? pureAcmCandidate : samsungCandidate;
    }

    /**
     * API 19-safe USB ProductName resolution:
     * 1) USB GET_DESCRIPTOR(STRING) over open UsbDeviceConnection (works on Android 4.4.2+)
     * 2) /sys/bus/usb/devices/<node>/product matching VID:PID hex (pre-permission fallback)
     * 3) UsbDevice.getProductName() via reflection on API 21+
     */
    private static String resolveProductName(UsbDevice dev, UsbDeviceConnection openConn) {
        if (dev == null) {
            return "";
        }
        if (openConn != null) {
            try {
                byte[] raw = openConn.getRawDescriptors();
                if (raw != null && raw.length > 15) {
                    int iProduct = raw[15] & 0xFF;
                    if (iProduct > 0) {
                        byte[] buf = new byte[256];
                        int n = openConn.controlTransfer(0x80, 0x06, 0x0300 | iProduct, 0x0409, buf, buf.length, 300);
                        if (n >= 4 && (buf[1] & 0xFF) == 0x03) {
                            int strLen = Math.min(n - 2, (buf[0] & 0xFF) - 2);
                            if (strLen > 0) {
                                String s = new String(buf, 2, strLen, Charset.forName("UTF-16LE")).trim();
                                if (s.length() > 0) {
                                    return s;
                                }
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        String sysProd = readProductFromSysfs(dev.getVendorId(), dev.getProductId());
        if (sysProd.length() > 0) {
            return sysProd;
        }
        if (Build.VERSION.SDK_INT >= 21) {
            try {
                Object v = UsbDevice.class.getMethod("getProductName").invoke(dev);
                if (v instanceof String) {
                    return ((String) v).trim();
                }
            } catch (Throwable ignored) {
            }
        }
        return "";
    }

    private static String readProductFromSysfs(int vid, int pid) {
        try {
            String vHex = String.format(Locale.US, "%04x", vid);
            String pHex = String.format(Locale.US, "%04x", pid);
            File root = new File("/sys/bus/usb/devices");
            File[] nodes = root.listFiles();
            if (nodes == null) {
                return "";
            }
            for (int i = 0; i < nodes.length; i++) {
                File dir = nodes[i];
                File vf = new File(dir, "idVendor");
                File pf = new File(dir, "idProduct");
                if (!vf.isFile() || !pf.isFile()) {
                    continue;
                }
                String v = readOneLine(vf).toLowerCase(Locale.US);
                String p = readOneLine(pf).toLowerCase(Locale.US);
                if (vHex.equals(v) && pHex.equals(p)) {
                    String prod = readOneLine(new File(dir, "product"));
                    if (prod.length() > 0) {
                        return prod;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return "";
    }

    private static String formatDeviceSummary(String vidPid, String productName) {
        return vidPid + (productName != null && productName.length() > 0 ? (" · " + productName) : " · (ProductName 미확인)");
    }

    boolean ensureConnected(boolean forceNow) {
        if (closed || !hudModeEnabled || usbManager == null) {
            return false;
        }
        synchronized (connLock) {
            if (connection != null && epOut != null) {
                if (!idMatchRequired || isCurrentConnectionMatchedLocked()) {
                    return true;
                }
                disconnectLocked();
                idMatchState = ID_MATCH_MISMATCH;
                selectedEndpointInfo = "송신 차단";
                statusText = "스캔 ID 불일치 - 송신 차단됨";
                return false;
            }
        }
        long now = SystemClock.elapsedRealtime();
        if (!forceNow) {
            if (now < reconnectNotBeforeMs) {
                return false;
            }
            if ((now - lastConnectAttemptMs) < REOPEN_DELAY_MS) {
                return false;
            }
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
            setDisconnectedNoTarget();
            return false;
        }

        UsbDevice target = findCandidateDevice();
        if (target == null) {
            setDisconnectedNoTarget();
            return false;
        }

        String vidPid = String.format(Locale.US, "%04x:%04x", target.getVendorId(), target.getProductId());
        String productName = resolveProductName(target, null);
        String detected = formatDeviceSummary(vidPid, productName);
        boolean pureAcm = isTargetPureAcm(target);

        if (idMatchRequired) {
            if (!pureAcm || (productName.length() > 0 && !isTargetProductName(productName))) {
                synchronized (connLock) {
                    disconnectLocked();
                    idMatchState = ID_MATCH_MISMATCH;
                    connectedVidPid = vidPid;
                    connectedProductName = productName;
                    detectedDeviceSummary = detected;
                    selectedEndpointInfo = "송신 차단";
                    statusText = "스캔 ID 불일치 - 송신 차단됨";
                }
                return false;
            }
        }

        if (!usbManager.hasPermission(target)) {
            connectedVidPid = vidPid;
            connectedProductName = productName;
            detectedDeviceSummary = detected;
            selectedEndpointInfo = "권한 확인";
            idMatchState = pureAcm && isTargetProductName(productName)
                    ? ID_MATCH_OK
                    : ID_MATCH_NONE;
            if (pureAcm && !isBlacklistedDevice(target) && tryAutoGrantPermission(target)) {
                return openNonAoaInterface(target);
            }
            int devId = target.getDeviceId();
            if (forceNow || devId != lastPermRequestedDeviceId) {
                lastPermRequestedDeviceId = devId;
                lastPermPath = PERM_PATH_FALLBACK_POPUP;
                Log.w(TAG, "[USB-PERM] " + PERM_PATH_FALLBACK_POPUP + " for " + vidPid + " (" + lastPermDetail + ")");
                boolean reqOk = requestPermissionInternal(appCtx, target);
                statusText = reqOk ? ("USB " + vidPid + " 권한 요청 중 (팝업)") : ("USB " + vidPid + " 권한 필요");
            } else {
                statusText = "USB " + vidPid + " 권한 필요";
            }
            return false;
        } else if (PERM_PATH_NONE.equals(lastPermPath)) {
            lastPermPath = PERM_PATH_ALREADY;
            lastPermDetail = "";
        }

        return openNonAoaInterface(target);
    }

    private void setDisconnectedNoTarget() {
        synchronized (connLock) {
            idMatchState = ID_MATCH_NONE;
            connectedVidPid = "";
            connectedProductName = "";
            selectedEndpointInfo = "";
            detectedDeviceSummary = "(연결 안 됨)";
            statusText = "연결 안 됨 (S9 미감지 · 1d74 차단)";
        }
    }

    /**
     * 3-tier silent USB permission grant strictly limited to target S9 pure-ACM (1d6b:0104, never 1d74):
     *   1) Direct IUsbManager.grantDevicePermission + setDevicePackage reflection
     *   2) system_server Binder op=15 (casper.ev.open.vehicle running as UID 1000)
     *   3) su chmod 666 /dev/bus/usb/<bus>/<dev> + openDevice accessibility probe
     * Falls back to standard requestPermission() popup only if all three fail.
     */
    private boolean tryAutoGrantPermission(UsbDevice target) {
        if (usbManager == null || target == null || isBlacklistedDevice(target) || !isTargetPureAcm(target)) {
            return false;
        }
        String pkg = appCtx.getPackageName();
        int uid = Process.myUid();
        int userId = uid / 100000;
        StringBuilder failNote = new StringBuilder(96);

        // Tier 1: Direct IUsbManager reflection inside app process
        try {
            Object usbBinder = Class.forName("android.os.ServiceManager")
                    .getMethod("getService", String.class)
                    .invoke(null, "usb");
            if (usbBinder != null) {
                Object iUsb = Class.forName("android.hardware.usb.IUsbManager$Stub")
                        .getMethod("asInterface", IBinder.class)
                        .invoke(null, usbBinder);
                if (iUsb != null) {
                    Method grant = iUsb.getClass().getMethod("grantDevicePermission", UsbDevice.class, int.class);
                    grant.invoke(iUsb, target, Integer.valueOf(uid));
                    try {
                        Method setPkg3 = iUsb.getClass().getMethod("setDevicePackage", UsbDevice.class, String.class, int.class);
                        setPkg3.invoke(iUsb, target, pkg, Integer.valueOf(userId));
                    } catch (NoSuchMethodException nsme) {
                        try {
                            Method setPkg2 = iUsb.getClass().getMethod("setDevicePackage", UsbDevice.class, String.class);
                            setPkg2.invoke(iUsb, target, pkg);
                        } catch (Throwable ignored2) {
                        }
                    } catch (Throwable ignoredSet) {
                    }
                    if (usbManager.hasPermission(target)) {
                        lastPermPath = PERM_PATH_AUTO_GRANT;
                        lastPermDetail = "IUsbManager direct";
                        Log.i(TAG, "[USB-PERM] " + PERM_PATH_AUTO_GRANT + " (direct)");
                        return true;
                    }
                    failNote.append("direct:no_perm ");
                }
            }
        } catch (Throwable t) {
            Throwable cause = t.getCause() != null ? t.getCause() : t;
            failNote.append("direct:").append(cause.getClass().getSimpleName()).append(' ');
        }

        // Tier 2: system_server vehicle-mod Binder op=15 (holds MANAGE_USB)
        try {
            IBinder veh = AbstractC0024g.n("casper.ev.open.vehicle");
            if (veh != null) {
                Parcel data = Parcel.obtain();
                Parcel reply = Parcel.obtain();
                String resp = "";
                try {
                    data.writeInterfaceToken("casper.ev.open.vehicle.IVehicle");
                    data.writeString(pkg);
                    target.writeToParcel(data, 0);
                    if (veh.transact(15, data, reply, 0)) {
                        resp = reply.readString();
                    }
                } finally {
                    data.recycle();
                    reply.recycle();
                }
                if ("ok".equals(resp) && usbManager.hasPermission(target)) {
                    lastPermPath = PERM_PATH_AUTO_GRANT;
                    lastPermDetail = "system_server op=15";
                    Log.i(TAG, "[USB-PERM] " + PERM_PATH_AUTO_GRANT + " (system_server op=15)");
                    return true;
                }
                failNote.append("sys:").append(resp != null && resp.length() > 0 ? resp : "empty").append(' ');
            } else {
                failNote.append("sys:no_svc ");
            }
        } catch (Throwable t) {
            failNote.append("sys:").append(t.getClass().getSimpleName()).append(' ');
        }

        // Tier 3: Root su chmod 666 on validated /dev/bus/usb/<bus>/<dev>
        try {
            String devPath = target.getDeviceName();
            if (devPath != null && USB_DEV_NODE_PATTERN.matcher(devPath).matches()) {
                int rc = runBoundedRootChmod(devPath);
                if (usbManager.hasPermission(target)) {
                    lastPermPath = PERM_PATH_ROOT_CHMOD;
                    lastPermDetail = devPath;
                    Log.i(TAG, "[USB-PERM] " + PERM_PATH_ROOT_CHMOD + " (" + devPath + ", hasPerm=true)");
                    return true;
                }
                UsbDeviceConnection probe = null;
                try {
                    probe = usbManager.openDevice(target);
                } catch (Throwable ignoredProbe) {
                }
                if (probe != null) {
                    try {
                        probe.close();
                    } catch (Throwable ignoredClose) {
                    }
                    lastPermPath = PERM_PATH_ROOT_CHMOD;
                    lastPermDetail = devPath + " (open ok)";
                    Log.i(TAG, "[USB-PERM] " + PERM_PATH_ROOT_CHMOD + " (" + devPath + ", open ok)");
                    return true;
                }
                failNote.append("chmod:rc=").append(rc);
            } else {
                failNote.append("chmod:bad_node");
            }
        } catch (Throwable t) {
            failNote.append("chmod:").append(t.getClass().getSimpleName());
        }

        lastPermDetail = failNote.toString().trim();
        return false;
    }

    private static int runBoundedRootChmod(String devPath) {
        java.lang.Process proc = null;
        try {
            proc = Runtime.getRuntime().exec(new String[]{"su", "-c", "chmod 666 " + devPath});
            long deadline = SystemClock.elapsedRealtime() + ROOT_CHMOD_TIMEOUT_MS;
            while (SystemClock.elapsedRealtime() < deadline) {
                try {
                    return proc.exitValue();
                } catch (IllegalThreadStateException notDone) {
                    try {
                        Thread.sleep(50L);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        return -2;
                    }
                }
            }
            proc.destroy();
            return -1;
        } catch (Throwable ignored) {
            return -3;
        } finally {
            if (proc != null) {
                try {
                    proc.destroy();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private boolean requestPermissionInternal(Context ctx, UsbDevice target) {
        if (usbManager == null || target == null) {
            return false;
        }
        try {
            Intent permIntent = new Intent(ACTION_USB_PERMISSION);
            permIntent.setPackage(appCtx.getPackageName());
            PendingIntent pi = PendingIntent.getBroadcast(
                    ctx != null ? ctx : appCtx, 0, permIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            usbManager.requestPermission(target, pi);
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "requestPermission failed: " + t.getClass().getSimpleName());
            return false;
        }
    }

    void onPermissionResult(UsbDevice dev, boolean granted) {
        if (!hudModeEnabled) {
            return;
        }
        if (granted) {
            synchronized (connLock) {
                reconnectNotBeforeMs = 0L;
                consecutiveDisconnectCycles = 0;
            }
            ensureConnected(true);
        } else {
            statusText = "USB 권한 거부됨 (수동 재요청 필요)";
        }
    }

    String requestPermissionForCandidate(Context ctx) {
        if (!hudModeEnabled) {
            return "HUD 모드 OFF — 관리자모드에서 HUD 모드를 먼저 켜세요";
        }
        if (usbManager == null) {
            return "UsbManager 없음";
        }
        try {
            UsbDevice target = findCandidateDevice();
            if (target == null) {
                setDisconnectedNoTarget();
                return "화이트리스트 S9 장치 없음 (1d74 내장 모뎀 차단됨)";
            }
            String vidPid = String.format(Locale.US, "%04x:%04x", target.getVendorId(), target.getProductId());
            if (idMatchRequired && !isTargetPureAcm(target)) {
                String prod = resolveProductName(target, null);
                idMatchState = ID_MATCH_MISMATCH;
                connectedVidPid = vidPid;
                connectedProductName = prod;
                detectedDeviceSummary = formatDeviceSummary(vidPid, prod);
                selectedEndpointInfo = "송신 차단";
                statusText = "스캔 ID 불일치 - 송신 차단됨";
                return "스캔 ID 불일치 (" + vidPid + ") — S9을 ACM(1d6b:0104) 모드로 전환하세요";
            }
            if (usbManager.hasPermission(target)) {
                if (PERM_PATH_NONE.equals(lastPermPath)) {
                    lastPermPath = PERM_PATH_ALREADY;
                    lastPermDetail = "";
                }
                boolean ok = ensureConnected(true);
                return ok ? ("권한 있음 · 연결 성공 (" + connectedVidPid + ")") : ("권한 있음 · " + statusText);
            }
            if (isTargetPureAcm(target) && !isBlacklistedDevice(target) && tryAutoGrantPermission(target)) {
                boolean ok = ensureConnected(true);
                return ok
                        ? ("자동 승인 성공 [" + lastPermPath + "] · 연결됨 (" + connectedVidPid + ")")
                        : ("자동 승인 [" + lastPermPath + "] · " + statusText);
            }
            lastPermRequestedDeviceId = target.getDeviceId();
            lastPermPath = PERM_PATH_FALLBACK_POPUP;
            Log.w(TAG, "[USB-PERM] " + PERM_PATH_FALLBACK_POPUP + " manual request (" + lastPermDetail + ")");
            if (requestPermissionInternal(ctx, target)) {
                return String.format(Locale.US, "권한 요청 발송 (%04x:%04x · %s)",
                        target.getVendorId(), target.getProductId(), PERM_PATH_FALLBACK_POPUP);
            }
            return "권한 요청 실패";
        } catch (Throwable t) {
            return "권한 요청 실패: " + t.getClass().getSimpleName();
        }
    }

    private boolean openNonAoaInterface(UsbDevice dev) {
        String vidPid = String.format(Locale.US, "%04x:%04x", dev.getVendorId(), dev.getProductId());
        InterfaceSelection sel = selectNonAoaInterface(dev);
        if (sel == null) {
            connectedVidPid = vidPid;
            selectedEndpointInfo = "CDC/Bulk OUT 없음";
            statusText = "USB " + vidPid + " 적합한 비-AOA Bulk OUT 인터페이스 없음";
            return false;
        }

        UsbDeviceConnection conn = null;
        boolean ctrlClaimed = false;
        boolean dataClaimed = false;
        String wireProd = "";
        try {
            conn = usbManager.openDevice(dev);
            if (conn == null) {
                statusText = "USB openDevice 실패 (" + vidPid + ")";
                return false;
            }
            wireProd = resolveProductName(dev, conn);
            boolean matched = isTargetPureAcm(dev) && isTargetProductName(wireProd);
            if (idMatchRequired && !matched) {
                conn.close();
                synchronized (connLock) {
                    disconnectLocked();
                    idMatchState = ID_MATCH_MISMATCH;
                    connectedVidPid = vidPid;
                    connectedProductName = wireProd;
                    detectedDeviceSummary = formatDeviceSummary(vidPid, wireProd);
                    selectedEndpointInfo = "송신 차단";
                    statusText = "스캔 ID 불일치 - 송신 차단됨";
                }
                Log.w(TAG, "Blocked mismatched USB device: " + vidPid + " product=" + wireProd);
                return false;
            }
            if (sel.ctrlIf != null) {
                ctrlClaimed = conn.claimInterface(sel.ctrlIf, true);
            }
            dataClaimed = conn.claimInterface(sel.dataIf, true);
            if (!dataClaimed) {
                if (ctrlClaimed) {
                    try {
                        conn.releaseInterface(sel.ctrlIf);
                    } catch (Throwable ignored) {
                    }
                }
                conn.close();
                statusText = "USB 인터페이스 점유 실패 (IF#" + sel.dataIf.getId() + ")";
                return false;
            }

            if (sel.isCdc) {
                configureCdcAcm(conn, sel.ctrlIf != null ? sel.ctrlIf.getId() : 0);
            }
        } catch (Throwable t) {
            if (conn != null) {
                if (dataClaimed) {
                    try {
                        conn.releaseInterface(sel.dataIf);
                    } catch (Throwable ignored) {
                    }
                }
                if (ctrlClaimed) {
                    try {
                        conn.releaseInterface(sel.ctrlIf);
                    } catch (Throwable ignored) {
                    }
                }
                try {
                    conn.close();
                } catch (Throwable ignored) {
                }
            }
            statusText = "USB 열기 예외: " + t.getClass().getSimpleName();
            return false;
        }

        String epDesc = String.format(Locale.US, "IF#%d %s (0x%02X) · EP 0x%02X OUT (%dB)",
                sel.dataIf.getId(),
                sel.isCdc ? "CDC-DATA" : "VENDOR",
                sel.dataIf.getInterfaceClass(),
                sel.outEp.getAddress(),
                sel.outEp.getMaxPacketSize());

        boolean finalMatched = isTargetPureAcm(dev) && isTargetProductName(wireProd);
        String detected = formatDeviceSummary(vidPid, wireProd);
        synchronized (connLock) {
            disconnectLocked();
            activeDevice = dev;
            connection = conn;
            claimedDataIf = sel.dataIf;
            claimedCtrlIf = ctrlClaimed ? sel.ctrlIf : null;
            epOut = sel.outEp;
            connectedVidPid = vidPid;
            connectedProductName = wireProd;
            detectedDeviceSummary = detected;
            idMatchState = finalMatched ? ID_MATCH_OK : ID_MATCH_MISMATCH;
            selectedEndpointInfo = epDesc;
            consecutiveErrors = 0;
            reconnectNotBeforeMs = 0L;
            statusText = finalMatched
                    ? ("ID 일치 확인 (" + vidPid + " · " + wireProd + ")")
                    : ("단방향 L2 직결 (" + vidPid + " · ID게이트 OFF)");
        }
        Log.i(TAG, "Opened non-AOA USB " + detected + " " + epDesc + " matched=" + finalMatched);
        return true;
    }

    private static void configureCdcAcm(UsbDeviceConnection conn, int ctrlIfId) {
        // SET_LINE_CODING: 115200 8N1 (little-endian 115200 = 0x0001C200)
        byte[] lineCoding = new byte[]{
            (byte) 0x00, (byte) 0xC2, (byte) 0x01, (byte) 0x00,
            (byte) 0x00, (byte) 0x00, (byte) 0x08
        };
        try {
            int r1 = conn.controlTransfer(CDC_REQ_TYPE_OUT_CLASS_IF, CDC_SET_LINE_CODING, 0, ctrlIfId, lineCoding, lineCoding.length, 500);
            int r2 = conn.controlTransfer(CDC_REQ_TYPE_OUT_CLASS_IF, CDC_SET_CONTROL_LINE_STATE, 0x0003, ctrlIfId, null, 0, 500);
            Log.i(TAG, "CDC-ACM configured if=" + ctrlIfId + " lineCoding=" + r1 + " dtrRts=" + r2);
        } catch (Throwable t) {
            Log.w(TAG, "CDC-ACM controlTransfer ignored: " + t.getMessage());
        }
    }

    /**
     * Unidirectional fire-and-forget L2 JSON send (zero ACK, timeout >= 500ms).
     * Only resets & closes the USB interface after MAX_CONSECUTIVE_ERRORS (5) consecutive failures,
     * then waits REOPEN_DELAY_MS (1000ms) before automatic reopen.
     */
    boolean sendL2Json(byte type, String json) {
        if (json == null) {
            return false;
        }
        byte[] payload = json.getBytes(UTF8);
        byte[] frame = encodeL2Frame(type, payload);
        if (frame == null) {
            return false;
        }
        return sendL2Bytes(frame, BULK_TIMEOUT_MS);
    }

    boolean sendL2Bytes(byte[] frame, int timeoutMs) {
        if (!hudModeEnabled || frame == null || frame.length < (L2_HEADER_SIZE + L2_TRAILER_SIZE)) {
            return false;
        }
        boolean hasRealConn;
        synchronized (connLock) {
            hasRealConn = (connection != null && epOut != null);
        }
        if (!hasRealConn && isEmuBridgeEnabled()) {
            return emitEmuBridgeFrame(frame);
        }
        if (!ensureConnected(false)) {
            return false;
        }
        if (idMatchRequired && idMatchState != ID_MATCH_OK) {
            return false;
        }
        int safeTimeout = Math.max(BULK_TIMEOUT_MS, timeoutMs);
        UsbDeviceConnection conn;
        UsbEndpoint outEp;
        synchronized (connLock) {
            conn = connection;
            outEp = epOut;
        }
        if (conn == null || outEp == null) {
            return false;
        }

        boolean ok = true;
        int lastErr = 0;
        synchronized (txLock) {
            int offset = 0;
            int totalLen = frame.length;
            while (offset < totalLen) {
                int chunk = Math.min(CHUNK_SIZE, totalLen - offset);
                int written;
                try {
                    if (offset == 0 && chunk == totalLen) {
                        written = conn.bulkTransfer(outEp, frame, totalLen, safeTimeout);
                    } else {
                        byte[] slice = new byte[chunk];
                        System.arraycopy(frame, offset, slice, 0, chunk);
                        written = conn.bulkTransfer(outEp, slice, chunk, safeTimeout);
                    }
                } catch (Throwable t) {
                    written = -1;
                }
                if (written <= 0) {
                    ok = false;
                    lastErr = written;
                    break;
                }
                offset += written;
            }
        }

        if (ok) {
            synchronized (connLock) {
                consecutiveErrors = 0;
                consecutiveDisconnectCycles = 0;
                totalTxCount++;
            }
            return true;
        }

        synchronized (connLock) {
            int errs = consecutiveErrors + 1;
            consecutiveErrors = errs;
            totalTxErrors++;
            Log.w(TAG, "USB bulkTransfer err=" + lastErr + " consecutive=" + errs + "/" + MAX_CONSECUTIVE_ERRORS);
            if (errs >= MAX_CONSECUTIVE_ERRORS) {
                disconnectLocked();
                consecutiveErrors = 0;
                int cycles = consecutiveDisconnectCycles + 1;
                consecutiveDisconnectCycles = cycles;
                long backoffMs = REOPEN_DELAY_MS << Math.min(2, Math.max(0, cycles - 1));
                if (backoffMs > MAX_BACKOFF_DELAY_MS) {
                    backoffMs = MAX_BACKOFF_DELAY_MS;
                }
                reconnectNotBeforeMs = SystemClock.elapsedRealtime() + backoffMs;
                if (cycles >= 2) {
                    statusText = "S9 수신 대기 (USB ON 확인 · " + (backoffMs / 1000L) + "초 뒤 재시도)";
                } else {
                    statusText = "연속 5회 오류 -> 해제 후 1초 뒤 재연결";
                }
            } else {
                statusText = "단방향 L2 송신 오류 (" + errs + "/" + MAX_CONSECUTIVE_ERRORS + ")";
            }
        }
        return false;
    }

    void onDeviceDetached(UsbDevice dev) {
        synchronized (connLock) {
            if (dev == null || dev.getDeviceId() == lastPermRequestedDeviceId) {
                lastPermRequestedDeviceId = -1;
            }
            if (activeDevice != null && (dev == null || activeDevice.getDeviceId() == dev.getDeviceId())) {
                disconnectLocked();
                idMatchState = ID_MATCH_NONE;
                connectedVidPid = "";
                connectedProductName = "";
                detectedDeviceSummary = "(연결 안 됨)";
                selectedEndpointInfo = "";
                consecutiveErrors = 0;
                consecutiveDisconnectCycles = 0;
                reconnectNotBeforeMs = 0L;
                statusText = "연결 안 됨 (USB 분리됨)";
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
        UsbDeviceConnection conn = connection;
        UsbInterface dataIf = claimedDataIf;
        UsbInterface ctrlIf = claimedCtrlIf;
        connection = null;
        claimedDataIf = null;
        claimedCtrlIf = null;
        epOut = null;
        activeDevice = null;
        if (conn != null) {
            if (dataIf != null) {
                try {
                    conn.releaseInterface(dataIf);
                } catch (Throwable ignored) {
                }
            }
            if (ctrlIf != null) {
                try {
                    conn.releaseInterface(ctrlIf);
                } catch (Throwable ignored) {
                }
            }
            try {
                conn.close();
            } catch (Throwable ignored) {
            }
        }
    }

    void close() {
        closed = true;
        disconnect("종료됨");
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

    private static String usbClassLabel(int cls) {
        switch (cls) {
            case UsbConstants.USB_CLASS_COMM:
                return "CDC-COMM";
            case UsbConstants.USB_CLASS_CDC_DATA:
                return "CDC-DATA";
            case UsbConstants.USB_CLASS_STILL_IMAGE:
                return "MTP/IMAGE";
            case UsbConstants.USB_CLASS_MASS_STORAGE:
                return "STORAGE";
            case UsbConstants.USB_CLASS_HUB:
                return "HUB";
            case UsbConstants.USB_CLASS_VENDOR_SPEC:
                return "VENDOR";
            default:
                return "CLS";
        }
    }

    /**
     * Diagnostic USB scanner dumping VID:PID, ProductName, Interface Class, and ID-match comparison.
     */
    String inspectUsbDevices() {
        boolean modeOn = hudModeEnabled;
        StringBuilder sb = new StringBuilder(1024);
        sb.append(modeOn
                ? "[UsbManager 전체 USB 장치 스캔]\n"
                : "[UsbManager 전체 USB 장치 스캔 (HUD 모드 OFF · 필터 미적용)]\n");
        if (usbManager == null) {
            sb.append("  UsbManager unavailable\n");
        } else {
            try {
                HashMap<String, UsbDevice> map = usbManager.getDeviceList();
                if (map == null || map.isEmpty()) {
                    sb.append("  (연결된 USB 장치 없음)\n");
                } else {
                    for (Map.Entry<String, UsbDevice> e : map.entrySet()) {
                        UsbDevice d = e.getValue();
                        int vid = d.getVendorId();
                        int pid = d.getProductId();
                        String prod = resolveProductName(d, null);
                        String tag = "";
                        if (modeOn) {
                            if (vid == VID_TELEMATICS_MODEM) {
                                tag = " [내장모뎀-1d74-차단]";
                            } else if (isTargetPureAcm(d) && isTargetProductName(prod)) {
                                tag = " [S9-HUD 일치]";
                            } else if (isTargetPureAcm(d)) {
                                tag = prod.length() == 0 ? " [1d6b:0104 · Product권한확인]" : " [1d6b:0104-이름불일치]";
                            } else if (vid == VID_SAMSUNG) {
                                tag = " [SAMSUNG-비일치]";
                            } else if (vid == VID_GOOGLE_AOA && pid >= PID_AOA_MIN && pid <= PID_AOA_MAX) {
                                tag = " [AOA-차단]";
                            } else if (vid == VID_APPLE) {
                                tag = " [APPLE-차단]";
                            } else {
                                tag = " [미등록-차단]";
                            }
                        }
                        sb.append(String.format(Locale.US, "  %04x:%04x prod=\"%s\" if=%d perm=%s%s\n",
                                vid, pid, prod.length() > 0 ? prod : "(미확인)",
                                d.getInterfaceCount(),
                                usbManager.hasPermission(d) ? "OK" : "NO", tag));
                        for (int i = 0; i < d.getInterfaceCount(); i++) {
                            UsbInterface uif = d.getInterface(i);
                            UsbEndpoint out = findBulkOut(uif);
                            int cls = uif.getInterfaceClass();
                            String clsTag = " " + usbClassLabel(cls);
                            if (modeOn) {
                                if (isAdbInterface(uif)) {
                                    clsTag += "/ADB(제외)";
                                } else if (isMtpInterface(uif)) {
                                    clsTag += "/MTP(제외)";
                                } else if (isSamsungConnGadget(d, uif)) {
                                    clsTag += "/CONN_GADGET(제외)";
                                }
                            }
                            sb.append(String.format(Locale.US, "    IF#%d cls=0x%02X(%s) sub=0x%02X proto=0x%02X bulkOut=%s\n",
                                    uif.getId(), cls, clsTag.trim(),
                                    uif.getInterfaceSubclass(), uif.getInterfaceProtocol(),
                                    out != null ? String.format(Locale.US, "0x%02X(%dB)", out.getAddress(), out.getMaxPacketSize()) : "-"));
                        }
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
                    String mfg = readOneLine(new File(dir, "manufacturer"));
                    String prod = readOneLine(new File(dir, "product"));
                    String ser = readOneLine(new File(dir, "serial"));
                    sb.append("  ").append(dir.getName()).append("  ").append(v).append(':').append(p);
                    if (mfg.length() > 0 || prod.length() > 0 || ser.length() > 0) {
                        sb.append(" (").append(mfg).append(' ').append(prod);
                        if (ser.length() > 0) {
                            sb.append(" sn=").append(ser);
                        }
                        sb.append(')');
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
        if (!modeOn) {
            sb.append("HUD 모드: OFF (USB 화이트/블랙리스트 미적용 · 송신 비활성)");
            return sb.toString();
        }
        String verdict;
        if (idMatchState == ID_MATCH_OK) {
            verdict = "일치(Matched)";
        } else if (idMatchState == ID_MATCH_MISMATCH) {
            verdict = "스캔 ID 불일치 - 송신 차단됨";
        } else {
            verdict = "연결 안 됨";
        }
        sb.append("목표 ID: ").append(getTargetIdSummary()).append('\n');
        sb.append("감지 ID: ").append(detectedDeviceSummary).append('\n');
        sb.append("게이트: ").append(idMatchRequired ? "ON" : "OFF")
                .append(" · 판정: ").append(verdict)
                .append(" · 권한경로=").append(lastPermPath)
                .append(" · EP=").append(selectedEndpointInfo.length() > 0 ? selectedEndpointInfo : "-");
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
}
