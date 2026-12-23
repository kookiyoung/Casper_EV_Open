package casper.ev.open.app;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Parcel;
import android.os.Process;
import android.os.SystemClock;
import android.util.Log;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Background bridge service feeding Galaxy S9 HUD (Casper-S9-HUD):
 * - Speed: ISystemService tx=33
 * - Wireless AA (Primary): HUD_AA_TBT & HUD_AA_LANES broadcasts from AaTurns.java
 * - Stock Navi (Secondary) & Speed Camera: casper.ev.open.vehicle Binder op=11 (200ms poll)
 * - Priority merge: AA (<=15s) > Stock (<=15s) > NONE; stock speed cam merges during AA
 * - Adaptive TX rate: 10-20Hz (default 15Hz) active, 2Hz (500ms) idle heartbeat
 *
 * Strictly isolated on a background HandlerThread and guarded against any runtime failure.
 */
public class HudBridgeService extends Service {

    static final String ACTION_AA_TBT = "casper.ev.open.app.HUD_AA_TBT";
    static final String ACTION_AA_LANES = "casper.ev.open.app.HUD_AA_LANES";
    private static final String LANE_LOG_NAME = "hud-lanes.log";
    private static final long LANE_LOG_MAX = 524288L;
    private static final long STALE_MS = 15000L;
    private static final long VEH_POLL_MS = 200L;
    private static final Charset UTF8 = Charset.forName("UTF-8");

    static final class LiveSnapshot {
        boolean running;
        boolean enabled;
        String configHost = "auto";
        String resolvedHost = "";
        int udpPort = HudSender.DEFAULT_UDP_PORT;
        int tcpPort = HudSender.DEFAULT_TCP_PORT;
        int hz = HudSender.DEFAULT_HZ;
        String transport = "usb";
        boolean usbConnected;
        String usbStatus = "USB 대기 중";
        String usbVidPid = "";
        String usbEndpointInfo = "";
        int usbConsecutiveErrors;
        long seq;
        long txCount;
        long txErrors;
        int speedKmh;
        String activeSource = "NONE";
        String dir = "NONE";
        int distM;
        int camLimit;
        int camDistM;
        boolean camSection;
        String lanesJson = "";
        String gear = "";
        String sasAngle = "";
        String turnSignal = "NONE";
        String mediaStatus = "대기 중";
        int lruCount;
        int rawSpeedKmh;
        float gpsSpeedKmh = -1f;
        boolean gpsFresh;
        String speedSource = "MICOM_TX33";
        boolean calEnabled;
        float calScale = 1.0f;
        float calOffset = 0.0f;
        int calSampleCount;
        float calRecScale = 1.0f;
        float calRecOffset = 0.0f;
        String calBandSummary = "";
    }

    private static volatile HudBridgeService sInstance = null;

    private HandlerThread workerThread;
    private Handler workerHandler;
    private HudSender sender;
    private volatile boolean running = false;

    // Wireless AA state
    private volatile boolean aaLive = false;
    private volatile String aaDir = "NONE";
    private volatile int aaDistM = 0;
    private volatile long aaTbtMs = 0L;
    private volatile String aaLanesJson = "";
    private volatile long aaLanesMs = 0L;

    // Stock Navi / Speed Camera cache from vehicle-mod op=11
    private volatile String stockTbtDir = "NONE";
    private volatile int stockTbtDistM = 0;
    private volatile long stockTbtAgeMs = -1L;
    private volatile int stockCamDistM = 0;
    private volatile int stockCamLimit = 0;
    private volatile boolean stockCamSection = false;
    private volatile long stockCamAgeMs = -1L;
    private volatile String stockLanesJson = "";
    private volatile long stockLanesAgeMs = -1L;
    private volatile int cachedSpdLimit = 0;
    private volatile String cachedWarnZone = "";
    private volatile String vehGear = "";
    private volatile String vehSas = "";
    private volatile String vehTurnSignal = "NONE";
    private volatile boolean vehBcwLeft = false;
    private volatile boolean vehBcwRight = false;
    private long lastVehPollMs = 0L;

    // Merged snapshot for UI & change detection
    private volatile int lastSpeed = 0;
    private volatile String lastSource = "NONE";
    private volatile String lastDir = "NONE";
    private volatile int lastDistM = 0;
    private volatile int lastCamLimit = 0;
    private volatile int lastCamDistM = 0;
    private volatile boolean lastCamSection = false;
    private volatile String lastLanesJson = "";
    private String lastLoggedLanes = "";

    private final SimpleDateFormat logFmt = new SimpleDateFormat("MM-dd HH:mm:ss.SSS", Locale.US);

    static boolean isEnabled(Context ctx) {
        if (ctx == null) {
            return true;
        }
        try {
            HudSender probe = new HudSender(ctx);
            boolean en = probe.getConfigSnapshot().enabled;
            probe.close();
            return en;
        } catch (Throwable ignored) {
            return true;
        }
    }

    static void start(Context ctx) {
        if (ctx == null) {
            return;
        }
        try {
            ctx.startService(new Intent(ctx, HudBridgeService.class));
        } catch (Throwable ignored) {
        }
    }

    static void stop(Context ctx) {
        if (ctx == null) {
            return;
        }
        try {
            ctx.stopService(new Intent(ctx, HudBridgeService.class));
        } catch (Throwable ignored) {
        }
    }

    static void onNowPlaying(Context ctx, String title, String artist, byte[] artBytes) {
        try {
            HudBridgeService inst = sInstance;
            if (inst != null && inst.sender != null) {
                inst.sender.sendMediaAsync(title, artist, artBytes, false);
                return;
            }
            if (ctx != null && isEnabled(ctx)) {
                start(ctx);
            }
        } catch (Throwable ignored) {
        }
    }

    static LiveSnapshot getLiveSnapshot(Context ctx) {
        LiveSnapshot snap = new LiveSnapshot();
        HudBridgeService inst = sInstance;
        if (inst != null && inst.sender != null) {
            HudSender.Config cfg = inst.sender.getConfigSnapshot();
            snap.running = inst.running;
            snap.enabled = cfg.enabled;
            snap.configHost = cfg.host;
            snap.resolvedHost = inst.sender.getResolvedHost();
            snap.udpPort = cfg.udpPort;
            snap.tcpPort = cfg.tcpPort;
            snap.hz = cfg.hz;
            snap.transport = cfg.transport;
            snap.usbConnected = inst.sender.isUsbConnected();
            snap.usbStatus = inst.sender.getUsbStatusText();
            snap.usbVidPid = inst.sender.getConnectedVidPid();
            snap.usbEndpointInfo = inst.sender.getSelectedEndpointInfo();
            snap.usbConsecutiveErrors = inst.sender.getConsecutiveErrors();
            snap.seq = inst.sender.getSeq();
            snap.txCount = inst.sender.getTxCount();
            snap.txErrors = inst.sender.getTxErrors();
            snap.speedKmh = inst.lastSpeed;
            snap.activeSource = inst.lastSource;
            snap.dir = inst.lastDir;
            snap.distM = inst.lastDistM;
            snap.camLimit = inst.lastCamLimit;
            snap.camDistM = inst.lastCamDistM;
            snap.camSection = inst.lastCamSection;
            snap.lanesJson = inst.lastLanesJson;
            snap.gear = inst.vehGear;
            snap.sasAngle = inst.vehSas;
            snap.turnSignal = inst.vehTurnSignal;
            snap.mediaStatus = inst.sender.getLastMediaStatus();
            snap.lruCount = inst.sender.getLruCount();
            fillCalSnapshot(ctx, snap);
        } else if (ctx != null) {
            try {
                HudSender probe = new HudSender(ctx);
                HudSender.Config cfg = probe.getConfigSnapshot();
                snap.enabled = cfg.enabled;
                snap.configHost = cfg.host;
                snap.resolvedHost = probe.resolveTargetHost(false);
                snap.udpPort = cfg.udpPort;
                snap.tcpPort = cfg.tcpPort;
                snap.hz = cfg.hz;
                snap.transport = cfg.transport;
                snap.usbConnected = probe.isUsbConnected();
                snap.usbStatus = probe.getUsbStatusText();
                probe.close();
            } catch (Throwable ignored) {
            }
            fillCalSnapshot(ctx, snap);
        }
        return snap;
    }

    private static void fillCalSnapshot(Context ctx, LiveSnapshot snap) {
        if (ctx == null) {
            return;
        }
        try {
            SpeedCalibrator.Snapshot cs = SpeedCalibrator.get(ctx).getSnapshot();
            snap.rawSpeedKmh = cs.rawKmh >= 0 ? cs.rawKmh : 0;
            snap.gpsSpeedKmh = cs.gpsKmh;
            snap.gpsFresh = cs.gpsFresh;
            snap.speedSource = cs.source;
            snap.calEnabled = cs.calEnabled;
            snap.calScale = cs.calScale;
            snap.calOffset = cs.calOffset;
            snap.calSampleCount = cs.sampleCount;
            snap.calRecScale = cs.recScale;
            snap.calRecOffset = cs.recOffset;
            snap.calBandSummary = cs.bandSummary;
        } catch (Throwable ignored) {
        }
    }

    static String inspectUsbDevices(Context ctx) {
        HudBridgeService inst = sInstance;
        if (inst != null && inst.sender != null) {
            return inst.sender.getUsbHost().inspectUsbDevices();
        }
        if (ctx == null) {
            return "Context 없음";
        }
        HudUsbHost temp = new HudUsbHost(ctx);
        try {
            return temp.inspectUsbDevices();
        } finally {
            temp.close();
        }
    }

    static String requestUsbPermissionAndConnect(Context ctx) {
        HudBridgeService inst = sInstance;
        if (inst != null && inst.sender != null) {
            return inst.sender.getUsbHost().requestPermissionForCandidate(ctx);
        }
        if (ctx != null) {
            start(ctx);
            HudUsbHost temp = new HudUsbHost(ctx);
            try {
                return temp.requestPermissionForCandidate(ctx);
            } finally {
                temp.close();
            }
        }
        return "서비스 미실행";
    }

    static boolean sendCameraFrame(int format, int width, int height, int seq, long sentElapsedMs, byte[] data, int offset, int length) {
        HudBridgeService inst = sInstance;
        if (inst != null && inst.sender != null) {
            return inst.sender.sendCameraFrame(format, width, height, seq, sentElapsedMs, data, offset, length);
        }
        return false;
    }

    static boolean sendPreFramedCamera(byte[] frameBuf, int totalLen) {
        HudBridgeService inst = sInstance;
        if (inst != null && inst.sender != null) {
            return inst.sender.sendPreFramedCamera(frameBuf, totalLen);
        }
        return false;
    }

    static HudUsbHost.CameraAckSnapshot getLastCameraAck() {
        HudBridgeService inst = sInstance;
        if (inst != null && inst.sender != null) {
            return inst.sender.getUsbHost().getLastCameraAck();
        }
        return null;
    }

    static boolean isReverseGearActive() {
        HudBridgeService inst = sInstance;
        if (inst == null) {
            return false;
        }
        String g = inst.vehGear;
        if (g == null || g.length() == 0) {
            return false;
        }
        String u = g.trim().toUpperCase(Locale.US);
        return "R".equals(u) || "7".equals(u) || u.contains("REV");
    }

    static String probeCanSignals() {
        IBinder v = AbstractC0024g.n("casper.ev.open.vehicle");
        if (v == null) {
            return "casper.ev.open.vehicle 바인더 미연결 (에뮬레이터 또는 모드 미적재)";
        }
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            if (!v.transact(12, data, reply, 0)) {
                return "op=12 호출 실패 (vehicle-mod 1.9.2 이상 필요)";
            }
            String out = reply.readString();
            return (out != null && out.length() > 0) ? out : "(응답 없음)";
        } catch (Throwable t) {
            return "CAN 탐색 오류: " + t.getClass().getSimpleName();
        } finally {
            data.recycle();
            reply.recycle();
        }
    }

    static void reloadConfig() {
        HudBridgeService inst = sInstance;
        if (inst != null && inst.sender != null) {
            inst.sender.loadConfig(true);
            inst.sender.resolveTargetHost(true);
        }
    }

    static boolean saveConfig(Context ctx, boolean enabled, String host, int udpPort, int tcpPort, int hz, String transport) {
        HudBridgeService inst = sInstance;
        if (inst != null && inst.sender != null) {
            boolean ok = inst.sender.saveConfig(enabled, host, udpPort, tcpPort, hz, transport);
            if (ok) {
                inst.sender.resolveTargetHost(true);
            }
            return ok;
        }
        try {
            HudSender probe = new HudSender(ctx);
            boolean ok = probe.saveConfig(enabled, host, udpPort, tcpPort, hz, transport);
            probe.close();
            return ok;
        } catch (Throwable ignored) {
            return false;
        }
    }

    static boolean sendSimulationTelemetry(Context ctx, final int speedKmh, final String dir, final int distM,
                                           final int camLimit, final int camDistM, final boolean camSection, final String lanesJson) {
        final HudBridgeService inst = sInstance;
        if (inst != null && inst.sender != null && inst.workerHandler != null) {
            inst.workerHandler.post(new Runnable() {
                @Override
                public void run() {
                    try {
                        inst.sender.sendTelemetry(speedKmh, dir, distM, camLimit, camDistM, camSection, lanesJson);
                    } catch (Throwable ignored) {
                    }
                }
            });
            return true;
        }
        if (ctx == null) {
            return false;
        }
        new Thread(new Runnable() {
            @Override
            public void run() {
                HudSender temp = null;
                try {
                    temp = new HudSender(ctx);
                    temp.sendTelemetry(speedKmh, dir, distM, camLimit, camDistM, camSection, lanesJson);
                } catch (Throwable ignored) {
                } finally {
                    if (temp != null) {
                        temp.close();
                    }
                }
            }
        }, "casper-hud-sim").start();
        return true;
    }

    static void sendSimulationMedia(Context ctx, String title, String artist, byte[] artBytes, boolean forceArt) {
        HudBridgeService inst = sInstance;
        if (inst != null && inst.sender != null) {
            inst.sender.sendMediaAsync(title, artist, artBytes, forceArt);
            return;
        }
        if (ctx != null) {
            start(ctx);
        }
    }

    static void clearMediaCache() {
        HudBridgeService inst = sInstance;
        if (inst != null && inst.sender != null) {
            inst.sender.clearMediaCache();
        }
    }

    private final BroadcastReceiver aaReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent == null) {
                return;
            }
            String action = intent.getAction();
            long now = SystemClock.elapsedRealtime();
            if (ACTION_AA_TBT.equals(action)) {
                boolean live = intent.getBooleanExtra("live", false);
                String dir = intent.getStringExtra("dir");
                int distM = intent.getIntExtra("dist_m", 0);
                aaLive = live;
                aaDir = (live && dir != null && dir.length() > 0) ? dir : "NONE";
                aaDistM = live ? Math.max(0, distM) : 0;
                aaTbtMs = live ? now : 0L;
            } else if (ACTION_AA_LANES.equals(action)) {
                String json = intent.getStringExtra("lanes_json");
                aaLanesJson = json != null ? json : "";
                aaLanesMs = aaLanesJson.length() > 0 ? now : 0L;
            }
        }
    };

    private final BroadcastReceiver usbReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent == null || sender == null) {
                return;
            }
            String action = intent.getAction();
            final UsbDevice dev = (UsbDevice) intent.getParcelableExtra(UsbManager.EXTRA_DEVICE);
            if (UsbManager.ACTION_USB_DEVICE_DETACHED.equals(action)) {
                sender.getUsbHost().onDeviceDetached(dev);
            } else if (UsbManager.ACTION_USB_DEVICE_ATTACHED.equals(action)
                    || HudUsbHost.ACTION_USB_PERMISSION.equals(action)) {
                Handler h = workerHandler;
                if (h != null) {
                    h.post(new Runnable() {
                        @Override
                        public void run() {
                            if (sender != null) {
                                sender.getUsbHost().ensureConnected(true);
                            }
                        }
                    });
                }
            }
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();
        sInstance = this;
        sender = new HudSender(this);
        try {
            SpeedCalibrator.get(this).startGps(this);
        } catch (Throwable ignored) {
        }
        try {
            IntentFilter filter = new IntentFilter();
            filter.addAction(ACTION_AA_TBT);
            filter.addAction(ACTION_AA_LANES);
            registerReceiver(aaReceiver, filter);
        } catch (Throwable ignored) {
        }
        try {
            IntentFilter uFilter = new IntentFilter();
            uFilter.addAction(UsbManager.ACTION_USB_DEVICE_ATTACHED);
            uFilter.addAction(UsbManager.ACTION_USB_DEVICE_DETACHED);
            uFilter.addAction(HudUsbHost.ACTION_USB_PERMISSION);
            registerReceiver(usbReceiver, uFilter);
        } catch (Throwable ignored) {
        }
        workerThread = new HandlerThread("casper-hud-bridge", Process.THREAD_PRIORITY_BACKGROUND);
        workerThread.start();
        workerHandler = new Handler(workerThread.getLooper());
        running = true;
        workerHandler.post(tickRunnable);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        running = false;
        if (sInstance == this) {
            sInstance = null;
        }
        try {
            unregisterReceiver(aaReceiver);
        } catch (Throwable ignored) {
        }
        try {
            unregisterReceiver(usbReceiver);
        } catch (Throwable ignored) {
        }
        if (workerHandler != null) {
            workerHandler.removeCallbacks(tickRunnable);
        }
        if (workerThread != null) {
            try {
                workerThread.quitSafely();
            } catch (Throwable ignored) {
            }
            workerThread = null;
            workerHandler = null;
        }
        if (sender != null) {
            sender.close();
            sender = null;
        }
        try {
            SpeedCalibrator.get(this).stopGps();
        } catch (Throwable ignored) {
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private final Runnable tickRunnable = new Runnable() {
        @Override
        public void run() {
            if (!running || sender == null) {
                return;
            }
            long delayMs = 500L;
            try {
                sender.loadConfig(false);
                HudSender.Config cfg = sender.getConfigSnapshot();
                if (!cfg.enabled) {
                    delayMs = 2000L;
                } else {
                    delayMs = runCycle(cfg);
                }
            } catch (Throwable ignored) {
            }
            Handler h = workerHandler;
            if (running && h != null) {
                h.postDelayed(this, delayMs);
            }
        }
    };

    private long runCycle(HudSender.Config cfg) {
        long now = SystemClock.elapsedRealtime();

        // 1) Read unified cluster speed (op=13 -> tx=33 fallback) + steady-speed GPS calibration
        int speedKmh = 0;
        try {
            int cal = SpeedCalibrator.get(this).sampleAndGetCalibratedSpeed();
            if (cal >= 0) {
                speedKmh = Math.max(0, Math.min(399, cal));
            }
        } catch (Throwable ignored) {
        }

        // 2) Poll vehicle-mod op=11 every 200ms
        if ((now - lastVehPollMs) >= VEH_POLL_MS) {
            lastVehPollMs = now;
            pollVehicleHud();
        }

        // 3) Priority merge: Wireless AA (<=15s) > Stock Navi (<=15s) > NONE
        boolean aaTbtFresh = aaLive && aaTbtMs > 0L && (now - aaTbtMs) <= STALE_MS;
        boolean stockTbtFresh = stockTbtAgeMs >= 0L && stockTbtAgeMs <= STALE_MS && !"NONE".equals(stockTbtDir);
        String source = "NONE";
        String dir = "NONE";
        int distM = 0;
        if (aaTbtFresh) {
            source = "AA";
            dir = aaDir;
            distM = aaDistM;
        } else if (stockTbtFresh) {
            source = "STOCK";
            dir = stockTbtDir;
            distM = stockTbtDistM;
        }

        boolean aaLanesFresh = aaLanesMs > 0L && (now - aaLanesMs) <= STALE_MS && aaLanesJson.length() > 2;
        boolean stockLanesFresh = stockLanesAgeMs >= 0L && stockLanesAgeMs <= STALE_MS && stockLanesJson.length() > 2;
        String lanesJson = aaLanesFresh ? aaLanesJson : (stockLanesFresh ? stockLanesJson : "");
        if ("NONE".equals(source) && lanesJson.length() > 2) {
            source = aaLanesFresh ? "AA" : "STOCK";
        }

        // 4) Speed camera merges even during Wireless AA
        boolean camFresh = stockCamAgeMs >= 0L && stockCamAgeMs <= STALE_MS;
        int camLimit = camFresh ? stockCamLimit : 0;
        int camDistM = camFresh ? stockCamDistM : 0;
        boolean camSection = camFresh && stockCamSection;
        if (camLimit <= 0 && cachedSpdLimit > 0) {
            camLimit = cachedSpdLimit;
            if (cachedWarnZone != null) {
                String wz = cachedWarnZone.toUpperCase(Locale.US);
                if (wz.contains("SECTION") || cachedWarnZone.contains("구간")) {
                    camSection = true;
                }
            }
        }

        boolean changed = (speedKmh != lastSpeed)
                || !source.equals(lastSource)
                || !dir.equals(lastDir)
                || (distM != lastDistM)
                || (camLimit != lastCamLimit)
                || (camDistM != lastCamDistM)
                || (camSection != lastCamSection)
                || !lanesJson.equals(lastLanesJson);

        if (lanesJson.length() > 2 && !lanesJson.equals(lastLoggedLanes)) {
            lastLoggedLanes = lanesJson;
            logLaneGuidance(source, lanesJson);
        } else if (lanesJson.length() == 0) {
            lastLoggedLanes = "";
        }

        lastSpeed = speedKmh;
        lastSource = source;
        lastDir = dir;
        lastDistM = distM;
        lastCamLimit = camLimit;
        lastCamDistM = camDistM;
        lastCamSection = camSection;
        lastLanesJson = lanesJson;

        sender.sendTelemetry(speedKmh, dir, distM, camLimit, camDistM, camSection, lanesJson,
                vehTurnSignal, vehBcwLeft, vehBcwRight);

        if (sender.isUsbConnected()) {
            int clampedHz = Math.max(HudSender.MIN_HZ, Math.min(HudSender.MAX_HZ, cfg.hz));
            return Math.max(50L, 1000L / clampedHz);
        }
        return 500L;
    }

    private void pollVehicleHud() {
        IBinder v = AbstractC0024g.n("casper.ev.open.vehicle");
        if (v == null) {
            stockTbtAgeMs = -1L;
            stockCamAgeMs = -1L;
            stockLanesAgeMs = -1L;
            return;
        }
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            if (!v.transact(11, data, reply, 0)) {
                return;
            }
            String dump = reply.readString();
            if (dump == null || dump.length() == 0 || "refused".equals(dump) || dump.startsWith("error:")) {
                return;
            }
            int start = 0;
            int len = dump.length();
            while (start < len) {
                int nl = dump.indexOf('\n', start);
                int end = nl < 0 ? len : nl;
                int eq = dump.indexOf('=', start);
                if (eq > start && eq < end) {
                    String k = dump.substring(start, eq);
                    String val = dump.substring(eq + 1, end).trim();
                    if ("tbtDir".equals(k)) {
                        stockTbtDir = val.length() > 0 ? val : "NONE";
                    } else if ("tbtDistM".equals(k)) {
                        stockTbtDistM = parseIntSafe(val, 0);
                    } else if ("tbtAgeMs".equals(k)) {
                        stockTbtAgeMs = parseLongSafe(val, -1L);
                    } else if ("camDistM".equals(k)) {
                        stockCamDistM = parseIntSafe(val, 0);
                    } else if ("camLimit".equals(k)) {
                        stockCamLimit = parseIntSafe(val, 0);
                    } else if ("camSection".equals(k)) {
                        stockCamSection = "1".equals(val) || "true".equalsIgnoreCase(val);
                    } else if ("camAgeMs".equals(k)) {
                        stockCamAgeMs = parseLongSafe(val, -1L);
                    } else if ("lanesJson".equals(k)) {
                        stockLanesJson = val;
                    } else if ("lanesAgeMs".equals(k)) {
                        stockLanesAgeMs = parseLongSafe(val, -1L);
                    } else if ("spdLimit".equals(k)) {
                        cachedSpdLimit = parseIntSafe(val, 0);
                    } else if ("warnZone".equals(k)) {
                        cachedWarnZone = val;
                    } else if ("gear".equals(k)) {
                        vehGear = val;
                    } else if ("sas".equals(k)) {
                        vehSas = val;
                    } else if ("turnSignal".equals(k)) {
                        vehTurnSignal = val.length() > 0 ? val : "NONE";
                    } else if ("bcwLeft".equals(k)) {
                        vehBcwLeft = "1".equals(val) || "true".equalsIgnoreCase(val);
                    } else if ("bcwRight".equals(k)) {
                        vehBcwRight = "1".equals(val) || "true".equalsIgnoreCase(val);
                    }
                }
                if (nl < 0) {
                    break;
                }
                start = nl + 1;
            }
        } catch (Throwable ignored) {
        } finally {
            data.recycle();
            reply.recycle();
        }
    }

    private void logLaneGuidance(String source, String lanesJson) {
        try {
            Log.i("CasperHUD-TX", "src=" + source + " lanes=" + lanesJson);
        } catch (Throwable ignored) {
        }
        try {
            File f = new File(getFilesDir(), LANE_LOG_NAME);
            if (f.length() > LANE_LOG_MAX) {
                File old = new File(getFilesDir(), LANE_LOG_NAME + ".1");
                old.delete();
                f.renameTo(old);
            }
            String line = logFmt.format(new Date()) + " src=" + source + " lanes=" + lanesJson + "\n";
            FileOutputStream fos = new FileOutputStream(f, true);
            try {
                fos.write(line.getBytes(UTF8));
            } finally {
                try {
                    fos.close();
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static int parseIntSafe(String s, int def) {
        try {
            return Integer.parseInt(s);
        } catch (Throwable ignored) {
            return def;
        }
    }

    private static long parseLongSafe(String s, long def) {
        try {
            return Long.parseLong(s);
        } catch (Throwable ignored) {
            return def;
        }
    }
}
