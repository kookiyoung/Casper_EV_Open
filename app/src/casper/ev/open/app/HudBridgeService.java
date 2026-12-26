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
import java.lang.reflect.Method;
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
 * - Pure unidirectional non-AOA USB L2 framing at 10-20Hz (default 20Hz)
 * - Built-in 20Hz continuous simulator (static preset or 30s dynamic driving scenario)
 *   with automatic safety cutoff when live vehicle speed >= 3 km/h.
 *
 * Strictly isolated on a background HandlerThread and guarded against any runtime failure.
 */
public class HudBridgeService extends Service {

    static final String ACTION_AA_TBT = "casper.ev.open.app.HUD_AA_TBT";
    static final String ACTION_AA_LANES = "casper.ev.open.app.HUD_AA_LANES";
    static final String ACTION_AA_ENDED = "cs.evlink.cpwl.AA_ENDED";
    static final String ACTION_RECONNECT_WIRELESS_AA = "casper.ev.open.app.HUD_RECONNECT_WIRELESS_AA";
    private static final long AA_RECONNECT_STABILIZE_MS = 4000L;
    private static final long AA_RECONNECT_INTERVAL_MS = 10000L;
    private static final int AA_RECONNECT_MAX_ATTEMPTS = 3;
    private static final long AA_ATTACH_CORRELATION_MS = 30000L;
    static final int SIM_OFF = 0;
    static final int SIM_STATIC = 1;
    static final int SIM_SCENARIO = 2;
    private static final long SCENARIO_PERIOD_MS = 30000L;
    private static final String SCENARIO_LANES_STRAIGHT =
            "[{\"dirs\":[\"LEFT\"],\"rec\":false},{\"dirs\":[\"STRAIGHT\"],\"rec\":true},"
                    + "{\"dirs\":[\"STRAIGHT\"],\"rec\":true},{\"dirs\":[\"RIGHT\"],\"rec\":false}]";
    private static final String SCENARIO_LANES_RIGHT =
            "[{\"dirs\":[\"LEFT\"],\"rec\":false},{\"dirs\":[\"LEFT\",\"STRAIGHT\"],\"rec\":false},"
                    + "{\"dirs\":[\"STRAIGHT\"],\"rec\":false},{\"dirs\":[\"RIGHT\"],\"rec\":true}]";
    private static final String SCENARIO_LANES_LEFT =
            "[{\"dirs\":[\"LEFT\"],\"rec\":true},{\"dirs\":[\"LEFT\",\"STRAIGHT\"],\"rec\":true},"
                    + "{\"dirs\":[\"STRAIGHT\"],\"rec\":false},{\"dirs\":[\"RIGHT\"],\"rec\":false}]";
    private static final String LANE_LOG_NAME = "hud-lanes.log";
    private static final long LANE_LOG_MAX = 524288L;
    private static final long STALE_MS = 15000L;
    private static final long STOCK_TBT_MOVING_STALE_MS = 45000L;
    private static final long AA_SYS_LOST_GRACE_MS = 12000L;
    private static final long DEST_ARRIVE_HOLD_MS = 5000L;
    private static final long VEH_POLL_MS = 200L;
    private static final long AA_SYS_POLL_MS = 500L;
    private static volatile Method sSysPropGet = null;
    private static final Charset UTF8 = Charset.forName("UTF-8");

    static final class LiveSnapshot {
        boolean running;
        boolean enabled;
        int hz = HudSender.DEFAULT_HZ;
        boolean usbConnected;
        String usbStatus = "USB 대기 중";
        String usbVidPid = "";
        String usbEndpointInfo = "";
        String usbPermPath = HudUsbHost.PERM_PATH_NONE;
        String usbPermDetail = "";
        int usbConsecutiveErrors;
        boolean idMatchRequired = true;
        int idMatchState = HudUsbHost.ID_MATCH_NONE;
        String targetIdSummary = HudUsbHost.TARGET_VID_PID + " · " + HudUsbHost.TARGET_PRODUCT_NAME;
        String detectedIdSummary = "(연결 안 됨)";
        boolean aaAutoReconnect = true;
        boolean aaConnected;
        String aaReconnectStatus = "대기 중";
        int hudRemoteCfgVer;
        boolean hudMirrorH = true;
        boolean hudMirrorV = false;
        int hudDayNight = 0;
        int hudNightBrightPct = 70;
        boolean hudTunnelFast = true;
        boolean hudDayHbm = false;
        boolean hudCamView = false;
        boolean hudFilmMode = false;
        int hudTbtTtcSec = 30;
        int hudDesignStyle = HudSender.DEFAULT_DESIGN_STYLE;
        int simMode = SIM_OFF;
        String simLabel = "";
        long seq;
        long txCount;
        long txErrors;
        int speedKmh;
        String activeSource = "NONE";
        String dir = "NONE";
        int distM;
        String nextDir = "NONE";
        int nextDistM;
        String thirdDir = "NONE";
        int thirdDistM;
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
        String calGpsStatus = "";
        String speedSource = "MICOM_TX33";
        boolean calEnabled = true;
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
    private volatile int aaTbtEv = 0;
    private volatile int aaTbtSide = 0;
    private volatile int aaTbtExit = 0;
    private volatile int aaTbtAng = 0;
    private volatile String aaTbtRoad = "";
    private volatile int aaTbtCode = 0;
    private volatile String aaNextDir = "NONE";
    private volatile int aaNextDistM = 0;
    private volatile String aaThirdDir = "NONE";
    private volatile int aaThirdDistM = 0;
    private volatile long aaTbtMs = 0L;
    private volatile String aaLanesJson = "";
    private volatile long aaLanesMs = 0L;
    private volatile boolean aaDestArrived = false;
    private volatile long aaDestArrivedAtMs = 0L;
    private volatile String aaEtaText = "";
    private volatile int aaTripMeters = 0;
    private volatile long aaSysLostSinceMs = 0L;
    private volatile long lastSysAaPollMs = 0L;
    private volatile boolean cachedSysAa = false;
    private volatile boolean lastSysAaConnected = false;
    private volatile long lastS9UsbEventMs = 0L;
    private volatile int aaReconnectAttempt = 0;
    private volatile boolean aaReconnectScheduled = false;
    private volatile String aaReconnectStatus = "대기 중";

    // Stock Navi / Speed Camera cache from vehicle-mod op=11
    private volatile String stockTbtDir = "NONE";
    private volatile int stockTbtDistM = 0;
    private volatile String stockNextDir = "NONE";
    private volatile int stockNextDistM = 0;
    private volatile String stockThirdDir = "NONE";
    private volatile int stockThirdDistM = 0;
    private volatile long stockTbtAgeMs = -1L;
    private volatile int stockCamDistM = 0;
    private volatile int stockCamLimit = 0;
    private volatile boolean stockCamSection = false;
    private volatile long stockCamAgeMs = -1L;
    private volatile String stockLanesJson = "";
    private volatile long stockLanesAgeMs = -1L;
    private volatile int stockLanesDistM = -1;
    private final HudGuidanceEnhancer guidanceEnhancer = new HudGuidanceEnhancer();
    private volatile int cachedSpdLimit = 0;
    private volatile String cachedWarnZone = "";
    private volatile String vehGear = "";
    private volatile String vehSas = "";
    private volatile String vehTurnSignal = "NONE";
    private volatile boolean vehBcwLeft = false;
    private volatile boolean vehBcwRight = false;
    private volatile int vehEvBattPct = -1;
    private volatile int vehEvRangeKm = -1;
    private volatile int vehRegenLv = -1;
    private volatile boolean vehIPedal = false;
    private volatile boolean vehSccOn = false;
    private volatile int vehSccSet = 0;
    private volatile boolean vehLfaOn = false;
    private volatile String vehHoldState = "";
    private long lastVehPollMs = 0L;

    // Simulator state (20Hz continuous TX; auto-stops when live vehicle moves >= 3 km/h)
    private volatile int simMode = SIM_OFF;
    private volatile String simLabel = "";
    private volatile long simStartMs = 0L;
    private volatile int simSpeedKmh = 0;
    private volatile String simDir = "NONE";
    private volatile int simDistM = 0;
    private volatile String simNextDir = "NONE";
    private volatile int simNextDistM = 0;
    private volatile String simThirdDir = "NONE";
    private volatile int simThirdDistM = 0;
    private volatile int simCamLimit = 0;
    private volatile int simCamDistM = 0;
    private volatile boolean simCamSection = false;
    private volatile String simLanesJson = "";

    // Merged snapshot for UI & change detection
    private volatile int lastSpeed = 0;
    private volatile String lastSource = "NONE";
    private volatile String lastDir = "NONE";
    private volatile int lastDistM = 0;
    private volatile String lastNextDir = "NONE";
    private volatile int lastNextDistM = 0;
    private volatile String lastThirdDir = "NONE";
    private volatile int lastThirdDistM = 0;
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

    static void onUsbAttachedFromFilter(Context ctx, final UsbDevice dev) {
        if (dev == null || !HudUsbHost.isTargetPureAcm(dev)) {
            return;
        }
        try {
            HudBridgeService inst = sInstance;
            if (inst != null && inst.sender != null && inst.sender.getConfigSnapshot().enabled) {
                inst.lastS9UsbEventMs = SystemClock.elapsedRealtime();
                Handler h = inst.workerHandler;
                if (h != null) {
                    final HudBridgeService targetInst = inst;
                    h.post(new Runnable() {
                        @Override
                        public void run() {
                            if (targetInst.sender != null) {
                                targetInst.sender.getUsbHost().ensureConnected(true);
                            }
                        }
                    });
                }
                return;
            }
            if (ctx != null && isEnabled(ctx)) {
                start(ctx);
            }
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
            snap.hz = cfg.hz;
            snap.usbConnected = inst.sender.isUsbConnected();
            snap.usbStatus = inst.sender.getUsbStatusText();
            snap.usbVidPid = inst.sender.getConnectedVidPid();
            snap.usbEndpointInfo = inst.sender.getSelectedEndpointInfo();
            snap.usbConsecutiveErrors = inst.sender.getConsecutiveErrors();
            HudUsbHost host = inst.sender.getUsbHost();
            snap.usbPermPath = host.getLastPermPath();
            snap.usbPermDetail = host.getLastPermDetail();
            snap.idMatchRequired = cfg.idMatchRequired;
            snap.idMatchState = host.getIdMatchState();
            snap.targetIdSummary = host.getTargetIdSummary();
            snap.detectedIdSummary = host.getDetectedDeviceSummary();
            snap.aaAutoReconnect = cfg.aaAutoReconnect;
            snap.aaConnected = "1".equals(getSysProp("sys.evl.aa")) || inst.aaLive;
            snap.aaReconnectStatus = inst.aaReconnectStatus;
            snap.hudRemoteCfgVer = cfg.remoteCfgVer;
            snap.hudMirrorH = cfg.hudMirrorH;
            snap.hudMirrorV = cfg.hudMirrorV;
            snap.hudDayNight = cfg.hudDayNight;
            snap.hudNightBrightPct = cfg.hudNightBrightPct;
            snap.hudTunnelFast = cfg.hudTunnelFast;
            snap.hudDayHbm = cfg.hudDayHbm;
            snap.hudCamView = cfg.hudCamView;
            snap.hudFilmMode = cfg.hudFilmMode;
            snap.hudTbtTtcSec = cfg.hudTbtTtcSec;
            snap.hudDesignStyle = cfg.hudDesignStyle;
            snap.simMode = inst.simMode;
            snap.simLabel = inst.simLabel;
            snap.seq = inst.sender.getSeq();
            snap.txCount = inst.sender.getTxCount();
            snap.txErrors = inst.sender.getTxErrors();
            snap.speedKmh = inst.lastSpeed;
            snap.activeSource = inst.lastSource;
            snap.dir = inst.lastDir;
            snap.distM = inst.lastDistM;
            snap.nextDir = inst.lastNextDir;
            snap.nextDistM = inst.lastNextDistM;
            snap.thirdDir = inst.lastThirdDir;
            snap.thirdDistM = inst.lastThirdDistM;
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
                snap.running = false;
                snap.enabled = cfg.enabled;
                snap.hz = cfg.hz;
                snap.usbConnected = false;
                snap.usbStatus = cfg.enabled ? probe.getUsbStatusText() : "HUD 모드 OFF (USB 필터 미적용 · 송신 중지)";
                snap.idMatchRequired = cfg.idMatchRequired;
                snap.aaAutoReconnect = cfg.aaAutoReconnect;
                snap.aaConnected = "1".equals(getSysProp("sys.evl.aa"));
                snap.aaReconnectStatus = cfg.enabled ? "대기 중" : "HUD 모드 OFF";
                snap.hudRemoteCfgVer = cfg.remoteCfgVer;
                snap.hudMirrorH = cfg.hudMirrorH;
                snap.hudMirrorV = cfg.hudMirrorV;
                snap.hudDayNight = cfg.hudDayNight;
                snap.hudNightBrightPct = cfg.hudNightBrightPct;
                snap.hudTunnelFast = cfg.hudTunnelFast;
                snap.hudDayHbm = cfg.hudDayHbm;
                snap.hudCamView = cfg.hudCamView;
                snap.hudFilmMode = cfg.hudFilmMode;
                snap.hudTbtTtcSec = cfg.hudTbtTtcSec;
                snap.hudDesignStyle = cfg.hudDesignStyle;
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
            snap.calGpsStatus = cs.gpsStatus;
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
        HudSender probe = new HudSender(ctx);
        try {
            return probe.getUsbHost().inspectUsbDevices();
        } finally {
            probe.close();
        }
    }

    static String requestUsbPermissionAndConnect(Context ctx) {
        HudBridgeService inst = sInstance;
        if (inst != null && inst.sender != null) {
            return inst.sender.getUsbHost().requestPermissionForCandidate(ctx);
        }
        if (ctx != null) {
            HudSender probe = new HudSender(ctx);
            try {
                if (!probe.getConfigSnapshot().enabled) {
                    return "HUD 모드 OFF — 관리자모드에서 HUD 모드를 먼저 켜세요";
                }
                start(ctx);
                return probe.getUsbHost().requestPermissionForCandidate(ctx);
            } finally {
                probe.close();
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
        }
    }

    static boolean saveConfig(Context ctx, boolean enabled, int hz) {
        HudBridgeService inst = sInstance;
        if (inst != null && inst.sender != null) {
            return inst.sender.saveConfig(enabled, hz);
        }
        try {
            HudSender probe = new HudSender(ctx);
            boolean ok = probe.saveConfig(enabled, hz);
            probe.close();
            return ok;
        } catch (Throwable ignored) {
            return false;
        }
    }

    static boolean setHudModeEnabled(Context ctx, boolean enabled) {
        int hz = HudSender.DEFAULT_HZ;
        boolean idMatch = true;
        boolean aaReconnect = true;
        try {
            HudSender probe = new HudSender(ctx);
            HudSender.Config cfg = probe.getConfigSnapshot();
            hz = cfg.hz;
            idMatch = cfg.idMatchRequired;
            aaReconnect = cfg.aaAutoReconnect;
            probe.close();
        } catch (Throwable ignored) {
        }
        return saveConfig(ctx, enabled, hz, idMatch, aaReconnect);
    }

    static boolean saveConfig(Context ctx, boolean enabled, int hz, boolean idMatchRequired, boolean aaAutoReconnect) {
        HudBridgeService inst = sInstance;
        boolean ok;
        if (inst != null && inst.sender != null) {
            ok = inst.sender.saveConfig(enabled, hz, idMatchRequired, aaAutoReconnect);
            if (!enabled) {
                inst.simMode = SIM_OFF;
                inst.simLabel = "";
                inst.cancelAaReconnect("HUD 모드 OFF");
                inst.sender.getUsbHost().setHudModeEnabled(false);
            } else {
                inst.sender.getUsbHost().setHudModeEnabled(true);
                if (!aaAutoReconnect) {
                    inst.cancelAaReconnect("자동 재연결 OFF");
                }
            }
        } else {
            try {
                HudSender probe = new HudSender(ctx);
                ok = probe.saveConfig(enabled, hz, idMatchRequired, aaAutoReconnect);
                probe.close();
            } catch (Throwable ignored) {
                ok = false;
            }
        }
        if (ok && ctx != null) {
            if (!enabled) {
                stop(ctx);
            } else {
                start(ctx);
            }
        }
        return ok;
    }

    static boolean saveRemoteHudOptions(Context ctx, boolean mirrorH, boolean mirrorV, int dayNight,
                                          int nightBrightPct, boolean tunnelFast, boolean dayHbm, boolean camView) {
        return saveRemoteHudOptions(ctx, mirrorH, mirrorV, dayNight, nightBrightPct, tunnelFast, dayHbm, camView, false, 30, HudSender.DEFAULT_DESIGN_STYLE);
    }

    static boolean saveRemoteHudOptions(Context ctx, boolean mirrorH, boolean mirrorV, int dayNight,
                                          int nightBrightPct, boolean tunnelFast, boolean dayHbm, boolean camView,
                                          boolean filmMode) {
        return saveRemoteHudOptions(ctx, mirrorH, mirrorV, dayNight, nightBrightPct, tunnelFast, dayHbm, camView, filmMode, 30, HudSender.DEFAULT_DESIGN_STYLE);
    }

    static boolean saveRemoteHudOptions(Context ctx, boolean mirrorH, boolean mirrorV, int dayNight,
                                          int nightBrightPct, boolean tunnelFast, boolean dayHbm, boolean camView,
                                          boolean filmMode, int tbtTtcSec) {
        HudBridgeService inst = sInstance;
        int curStyle = (inst != null && inst.sender != null)
                ? inst.sender.getConfigSnapshot().hudDesignStyle
                : HudSender.DEFAULT_DESIGN_STYLE;
        return saveRemoteHudOptions(ctx, mirrorH, mirrorV, dayNight, nightBrightPct, tunnelFast, dayHbm, camView, filmMode, tbtTtcSec, curStyle);
    }

    static boolean saveRemoteHudDesignStyle(Context ctx, int designStyle) {
        HudBridgeService inst = sInstance;
        if (inst != null && inst.sender != null) {
            boolean ok = inst.sender.saveRemoteHudDesignStyle(designStyle);
            if (ok) {
                inst.triggerImmediateTick();
            }
            return ok;
        }
        if (ctx == null) {
            return false;
        }
        try {
            HudSender probe = new HudSender(ctx);
            try {
                return probe.saveRemoteHudDesignStyle(designStyle);
            } finally {
                probe.close();
            }
        } catch (Throwable ignored) {
            return false;
        }
    }

    static boolean saveRemoteHudOptions(Context ctx, boolean mirrorH, boolean mirrorV, int dayNight,
                                          int nightBrightPct, boolean tunnelFast, boolean dayHbm, boolean camView,
                                          boolean filmMode, int tbtTtcSec, int designStyle) {
        HudBridgeService inst = sInstance;
        if (inst != null && inst.sender != null) {
            boolean ok = inst.sender.saveRemoteHudOptions(mirrorH, mirrorV, dayNight,
                    nightBrightPct, tunnelFast, dayHbm, camView, filmMode, tbtTtcSec, designStyle);
            if (ok) {
                inst.triggerImmediateTick();
            }
            return ok;
        }
        if (ctx == null) {
            return false;
        }
        try {
            HudSender probe = new HudSender(ctx);
            try {
                return probe.saveRemoteHudOptions(mirrorH, mirrorV, dayNight,
                        nightBrightPct, tunnelFast, dayHbm, camView, filmMode, tbtTtcSec, designStyle);
            } finally {
                probe.close();
            }
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static String getSysProp(String key) {
        try {
            Method m = sSysPropGet;
            if (m == null) {
                m = Class.forName("android.os.SystemProperties").getMethod("get", String.class, String.class);
                sSysPropGet = m;
            }
            Object v = m.invoke(null, key, "");
            return v instanceof String ? ((String) v).trim() : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    private void cancelAaReconnect(String status) {
        Handler h = workerHandler;
        if (h != null) {
            h.removeCallbacks(aaReconnectRunnable);
        }
        aaReconnectScheduled = false;
        aaReconnectAttempt = 0;
        if (status != null) {
            aaReconnectStatus = status;
        }
    }

    private void maybeScheduleAaReconnect(String reason) {
        if (!running || sender == null) {
            return;
        }
        HudSender.Config cfg = sender.getConfigSnapshot();
        if (!cfg.aaAutoReconnect) {
            aaReconnectStatus = "끊김 감지 (자동 재연결 OFF)";
            return;
        }
        if (aaReconnectScheduled) {
            return;
        }
        Handler h = workerHandler;
        if (h == null) {
            return;
        }
        aaReconnectAttempt = 0;
        aaReconnectScheduled = true;
        aaReconnectStatus = "끊김 감지 · 4초 안정화 대기 중 (" + reason + ")";
        Log.i("CasperHUD-AA", "Wireless AA disconnect (" + reason + "), scheduling reconnect in 4s");
        h.removeCallbacks(aaReconnectRunnable);
        h.postDelayed(aaReconnectRunnable, AA_RECONNECT_STABILIZE_MS);
    }

    private final Runnable aaReconnectRunnable = new Runnable() {
        @Override
        public void run() {
            if (!running || sender == null) {
                return;
            }
            if ("1".equals(getSysProp("sys.evl.aa"))) {
                cancelAaReconnect("무선 AA 재연결 성공");
                return;
            }
            HudSender.Config cfg = sender.getConfigSnapshot();
            if (!cfg.aaAutoReconnect) {
                cancelAaReconnect("자동 재연결 중지(OFF)");
                return;
            }
            if (aaReconnectAttempt >= AA_RECONNECT_MAX_ATTEMPTS) {
                aaReconnectScheduled = false;
                aaReconnectStatus = "무선 AA 재연결 실패 (3/3 한도 도달 · 대기)";
                Log.w("CasperHUD-AA", aaReconnectStatus);
                return;
            }
            aaReconnectAttempt++;
            String btAddr = getSysProp("persist.sys.evl.aaaddr");
            try {
                Intent targeted = new Intent(ACTION_RECONNECT_WIRELESS_AA);
                targeted.setPackage("com.google.android.projection.sink");
                if (btAddr.length() >= 17) {
                    targeted.putExtra("bt_addr", btAddr);
                }
                sendBroadcast(targeted);
            } catch (Throwable t) {
                Log.w("CasperHUD-AA", "AA reconnect broadcast err: " + t.getClass().getSimpleName());
            }
            aaReconnectStatus = "무선 AA 재연결 시도 (" + aaReconnectAttempt + "/" + AA_RECONNECT_MAX_ATTEMPTS + ")"
                    + (btAddr.length() >= 17 ? "" : " · MAC 미저장");
            Log.i("CasperHUD-AA", aaReconnectStatus);
            Handler h = workerHandler;
            if (running && h != null) {
                h.postDelayed(this, AA_RECONNECT_INTERVAL_MS);
            }
        }
    };

    static boolean startStaticSimulation(Context ctx, String label, int speedKmh, String dir, int distM,
                                         int camLimit, int camDistM, boolean camSection, String lanesJson) {
        return startStaticSimulation(ctx, label, speedKmh, dir, distM, camLimit, camDistM, camSection, lanesJson,
                "NONE", 0, "NONE", 0);
    }

    static boolean startStaticSimulation(Context ctx, String label, int speedKmh, String dir, int distM,
                                         int camLimit, int camDistM, boolean camSection, String lanesJson,
                                         String nextDir, int nextDistM, String thirdDir, int thirdDistM) {
        if (sInstance == null && ctx != null) {
            start(ctx);
        }
        HudBridgeService inst = sInstance;
        if (inst == null) {
            return false;
        }
        inst.simSpeedKmh = Math.max(0, Math.min(399, speedKmh));
        inst.simDir = (dir != null && dir.length() > 0) ? dir : "NONE";
        inst.simDistM = Math.max(0, distM);
        inst.simNextDir = (nextDir != null && nextDir.length() > 0) ? nextDir : "NONE";
        inst.simNextDistM = Math.max(0, nextDistM);
        inst.simThirdDir = (thirdDir != null && thirdDir.length() > 0) ? thirdDir : "NONE";
        inst.simThirdDistM = Math.max(0, thirdDistM);
        inst.simCamLimit = Math.max(0, camLimit);
        inst.simCamDistM = Math.max(0, camDistM);
        inst.simCamSection = camSection;
        inst.simLanesJson = lanesJson != null ? lanesJson : "";
        inst.simStartMs = SystemClock.elapsedRealtime();
        inst.simLabel = (label != null && label.length() > 0) ? label : "고정 프리셋";
        inst.simMode = SIM_STATIC;
        inst.triggerImmediateTick();
        return true;
    }

    static boolean startDrivingScenario(Context ctx) {
        if (sInstance == null && ctx != null) {
            start(ctx);
        }
        HudBridgeService inst = sInstance;
        if (inst == null) {
            return false;
        }
        inst.simStartMs = SystemClock.elapsedRealtime();
        inst.simLabel = "주행 시나리오 (30초 루프)";
        inst.simMode = SIM_SCENARIO;
        inst.triggerImmediateTick();
        return true;
    }

    static void stopSimulation() {
        HudBridgeService inst = sInstance;
        if (inst == null) {
            return;
        }
        inst.simMode = SIM_OFF;
        inst.simLabel = "";
        inst.triggerImmediateTick();
    }

    private void triggerImmediateTick() {
        Handler h = workerHandler;
        if (running && h != null) {
            h.removeCallbacks(tickRunnable);
            h.post(tickRunnable);
        }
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
            if (intent == null || sender == null || !sender.getConfigSnapshot().enabled) {
                return;
            }
            String action = intent.getAction();
            long now = SystemClock.elapsedRealtime();
            if (ACTION_AA_TBT.equals(action)) {
                boolean live = intent.getBooleanExtra("live", false);
                String dir = intent.getStringExtra("dir");
                int distM = intent.getIntExtra("dist_m", 0);
                int ev = intent.getIntExtra("ev", 0);
                int side = intent.getIntExtra("side", 0);
                int rExit = intent.getIntExtra("r_exit", 0);
                int rAng = intent.getIntExtra("r_ang", 0);
                String road = intent.getStringExtra("road");
                int code = intent.getIntExtra("code", 0);
                String nextDir = intent.getStringExtra("next_dir");
                int nextDistM = intent.getIntExtra("next_dist_m", 0);
                String thirdDir = intent.getStringExtra("third_dir");
                int thirdDistM = intent.getIntExtra("third_dist_m", 0);
                boolean destArrived = intent.getBooleanExtra("dest_arrived", false);
                String etaText = intent.getStringExtra("eta_text");
                int tripM = intent.getIntExtra("trip_m", 0);
                String destName = intent.getStringExtra("dest_name");
                aaLive = live;
                aaDir = (live && dir != null && dir.length() > 0) ? dir : "NONE";
                aaDistM = live ? Math.max(0, distM) : 0;
                aaTbtEv = live ? Math.max(0, ev) : 0;
                aaTbtSide = live ? Math.max(0, side) : 0;
                aaTbtExit = live ? Math.max(0, rExit) : 0;
                aaTbtAng = live ? Math.max(0, rAng) : 0;
                aaTbtRoad = (live && road != null) ? road : "";
                aaTbtCode = live ? Math.max(0, code) : 0;
                aaNextDir = (live && nextDir != null && nextDir.length() > 0) ? nextDir : "NONE";
                aaNextDistM = (live && !"NONE".equals(aaNextDir)) ? Math.max(0, nextDistM) : 0;
                aaThirdDir = (live && thirdDir != null && thirdDir.length() > 0) ? thirdDir : "NONE";
                aaThirdDistM = (live && !"NONE".equals(aaThirdDir)) ? Math.max(0, thirdDistM) : 0;
                aaEtaText = (live && etaText != null) ? etaText : "";
                aaTripMeters = live ? Math.max(0, tripM) : 0;
                if (live && (destArrived || (ev == 19 && distM >= 0 && distM <= 20))) {
                    if (!aaDestArrived) {
                        aaDestArrived = true;
                        aaDestArrivedAtMs = now;
                    }
                } else {
                    aaDestArrived = false;
                    aaDestArrivedAtMs = 0L;
                }
                aaTbtMs = live ? now : 0L;
                if (live) {
                    cachedSysAa = true;
                    lastSysAaPollMs = now;
                }
                guidanceEnhancer.onAaTbtPacket(now, live, aaDir, aaDistM, aaTbtEv, aaTbtSide,
                        aaTbtExit, aaTbtAng, aaTbtRoad, aaTbtCode, destName, aaDestArrived);
                if (guidanceEnhancer.consumeDestChanged()) {
                    aaLanesJson = "";
                    aaLanesMs = 0L;
                }
                if (!live) {
                    aaLanesJson = "";
                    aaLanesMs = 0L;
                    aaDestArrived = false;
                    aaDestArrivedAtMs = 0L;
                    triggerImmediateTick();
                }
            } else if (ACTION_AA_LANES.equals(action)) {
                String json = intent.getStringExtra("lanes_json");
                aaLanesJson = json != null ? json : "";
                aaLanesMs = aaLanesJson.length() > 0 ? now : 0L;
            } else if (ACTION_AA_ENDED.equals(action)) {
                aaLive = false;
                aaDir = "NONE";
                aaDistM = 0;
                aaTbtEv = 0;
                aaTbtSide = 0;
                aaTbtExit = 0;
                aaTbtAng = 0;
                aaTbtRoad = "";
                aaTbtCode = 0;
                aaTbtMs = 0L;
                aaLanesJson = "";
                aaLanesMs = 0L;
                aaNextDir = "NONE";
                aaNextDistM = 0;
                aaThirdDir = "NONE";
                aaThirdDistM = 0;
                aaDestArrived = false;
                aaDestArrivedAtMs = 0L;
                aaEtaText = "";
                aaTripMeters = 0;
                guidanceEnhancer.onAaEnded();
                cachedSysAa = false;
                lastSysAaPollMs = now;
                triggerImmediateTick();
                lastSysAaConnected = false;
                Handler h = workerHandler;
                if (h != null) {
                    h.post(new Runnable() {
                        @Override
                        public void run() {
                            maybeScheduleAaReconnect("AA_ENDED 브로드캐스트");
                        }
                    });
                }
            }
        }
    };

    private final BroadcastReceiver usbReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent == null || sender == null || !sender.getConfigSnapshot().enabled) {
                return;
            }
            String action = intent.getAction();
            final UsbDevice dev = (UsbDevice) intent.getParcelableExtra(UsbManager.EXTRA_DEVICE);
            if (UsbManager.ACTION_USB_DEVICE_DETACHED.equals(action)) {
                sender.getUsbHost().onDeviceDetached(dev);
            } else if (UsbManager.ACTION_USB_DEVICE_ATTACHED.equals(action)) {
                if (dev == null || sender.getUsbHost().isWhitelistedS9(dev)) {
                    lastS9UsbEventMs = SystemClock.elapsedRealtime();
                }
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
            } else if (HudUsbHost.ACTION_USB_PERMISSION.equals(action)) {
                final boolean granted = intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false);
                Handler h = workerHandler;
                if (h != null) {
                    h.post(new Runnable() {
                        @Override
                        public void run() {
                            if (sender != null) {
                                sender.getUsbHost().onPermissionResult(dev, granted);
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
            filter.addAction(ACTION_AA_ENDED);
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
        workerThread = new HandlerThread("casper-hud-bridge", Process.THREAD_PRIORITY_MORE_FAVORABLE);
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
            workerHandler.removeCallbacks(aaReconnectRunnable);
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
            long cycleStart = SystemClock.elapsedRealtime();
            try {
                sender.loadConfig(false);
                HudSender.Config cfg = sender.getConfigRef();
                if (!cfg.enabled) {
                    sender.getUsbHost().setHudModeEnabled(false);
                    stopSelf();
                    return;
                } else {
                    long targetPeriod = runCycle(cfg);
                    long execMs = SystemClock.elapsedRealtime() - cycleStart;
                    delayMs = Math.max(5L, targetPeriod - execMs);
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
        int realSpeedKmh = 0;
        try {
            int cal = SpeedCalibrator.get(this).sampleAndGetCalibratedSpeed();
            if (cal >= 0) {
                realSpeedKmh = Math.max(0, Math.min(399, cal));
            }
        } catch (Throwable ignored) {
        }

        // Automotive safety guard: never let simulator mask live vehicle motion
        int curSimMode = simMode;
        if (curSimMode != SIM_OFF && realSpeedKmh >= 3) {
            simMode = SIM_OFF;
            simLabel = "";
            curSimMode = SIM_OFF;
            Log.i("CasperHUD-TX", "Auto-stopped HUD simulation: live vehicle motion detected (" + realSpeedKmh + " km/h)");
        }

        // 2) Poll vehicle-mod op=11 every 200ms
        if ((now - lastVehPollMs) >= VEH_POLL_MS) {
            lastVehPollMs = now;
            pollVehicleHud();
        }

        // 2.5) Observe Wireless AA connection transitions for bounded auto-reconnect (throttled 2Hz)
        boolean sysAaNow;
        if ((now - lastSysAaPollMs) >= AA_SYS_POLL_MS) {
            lastSysAaPollMs = now;
            sysAaNow = "1".equals(getSysProp("sys.evl.aa"));
            cachedSysAa = sysAaNow;
        } else {
            sysAaNow = cachedSysAa;
        }
        if (sysAaNow) {
            aaSysLostSinceMs = 0L;
            if (aaReconnectScheduled || aaReconnectAttempt > 0) {
                cancelAaReconnect("무선 AA 재연결 성공");
            }
            lastSysAaConnected = true;
        } else {
            if (aaSysLostSinceMs == 0L) {
                aaSysLostSinceMs = now;
            }
            if (lastSysAaConnected) {
                lastSysAaConnected = false;
                maybeScheduleAaReconnect("sys.evl.aa=0 감지");
            }
            // Clear latched AA route only if Wireless AA stayed disconnected past grace period
            if (aaLive && (now - aaSysLostSinceMs) > AA_SYS_LOST_GRACE_MS) {
                aaLive = false;
                aaLanesJson = "";
                aaLanesMs = 0L;
                aaDestArrived = false;
                aaDestArrivedAtMs = 0L;
                guidanceEnhancer.onAaEnded();
            }
        }

        int speedKmh;
        String source;
        String dir;
        int distM;
        String nextDir = "NONE";
        int nextDistM = 0;
        String thirdDir = "NONE";
        int thirdDistM = 0;
        int tbtEv = 0;
        int tbtSide = 0;
        int tbtExit = 0;
        int tbtAng = 0;
        String tbtRoad = "";
        int tbtCode = 0;
        int camLimit;
        int camDistM;
        boolean camSection;
        String lanesJson;

        if (curSimMode == SIM_STATIC) {
            speedKmh = simSpeedKmh;
            source = "SIM(고정)";
            dir = simDir;
            distM = simDistM;
            nextDir = simNextDir;
            nextDistM = simNextDistM;
            thirdDir = simThirdDir;
            thirdDistM = simThirdDistM;
            camLimit = simCamLimit;
            camDistM = simCamDistM;
            camSection = simCamSection;
            lanesJson = simLanesJson;
        } else if (curSimMode == SIM_SCENARIO) {
            long elapsed = now - simStartMs;
            if (elapsed < 0L) {
                elapsed = 0L;
            }
            float sec = (elapsed % SCENARIO_PERIOD_MS) / 1000.0f;
            if (sec < 6.0f) {
                float t = sec / 6.0f;
                speedKmh = Math.round(lerp(0f, 62f, t));
                dir = "STRAIGHT";
                distM = Math.round(lerp(450f, 340f, t));
                nextDir = "RIGHT";
                nextDistM = 500;
                thirdDir = "LEFT";
                thirdDistM = 1200;
                camLimit = 0;
                camDistM = 0;
                camSection = false;
                lanesJson = SCENARIO_LANES_STRAIGHT;
            } else if (sec < 13.0f) {
                float t = (sec - 6.0f) / 7.0f;
                speedKmh = (t < 0.5f)
                        ? Math.round(lerp(62f, 74f, t / 0.5f))
                        : Math.round(lerp(74f, 48f, (t - 0.5f) / 0.5f));
                dir = "RIGHT";
                distM = Math.round(lerp(340f, 150f, t));
                nextDir = "LEFT";
                nextDistM = 220;
                thirdDir = "SLIGHT_RIGHT";
                thirdDistM = 850;
                camLimit = 50;
                camDistM = Math.round(lerp(350f, 30f, t));
                camSection = true;
                lanesJson = SCENARIO_LANES_RIGHT;
            } else if (sec < 20.0f) {
                float t = (sec - 13.0f) / 7.0f;
                if (t < 0.55f) {
                    float u = t / 0.55f;
                    speedKmh = Math.round(lerp(48f, 28f, u));
                    dir = "RIGHT";
                    distM = Math.round(lerp(150f, 10f, u));
                    nextDir = "LEFT";
                    nextDistM = 220;
                    thirdDir = "SLIGHT_RIGHT";
                    thirdDistM = 850;
                    lanesJson = SCENARIO_LANES_RIGHT;
                } else {
                    float u = (t - 0.55f) / 0.45f;
                    speedKmh = Math.round(lerp(28f, 55f, u));
                    dir = "LEFT";
                    distM = Math.round(lerp(220f, 140f, u));
                    nextDir = "SLIGHT_RIGHT";
                    nextDistM = 400;
                    thirdDir = "DEST";
                    thirdDistM = 950;
                    lanesJson = SCENARIO_LANES_LEFT;
                }
                camLimit = 0;
                camDistM = 0;
                camSection = false;
            } else if (sec < 26.0f) {
                float t = (sec - 20.0f) / 6.0f;
                speedKmh = (t < 0.45f)
                        ? Math.round(lerp(55f, 68f, t / 0.45f))
                        : Math.round(lerp(68f, 42f, (t - 0.45f) / 0.55f));
                dir = "LEFT";
                distM = Math.round(lerp(140f, 15f, t));
                nextDir = "SLIGHT_RIGHT";
                nextDistM = 400;
                thirdDir = "DEST";
                thirdDistM = 950;
                camLimit = 60;
                camDistM = Math.round(lerp(240f, 40f, t));
                camSection = false;
                lanesJson = SCENARIO_LANES_LEFT;
            } else {
                float t = (sec - 26.0f) / 4.0f;
                speedKmh = Math.round(lerp(42f, 0f, t));
                dir = "NONE";
                distM = 0;
                nextDir = "NONE";
                nextDistM = 0;
                thirdDir = "NONE";
                thirdDistM = 0;
                camLimit = 0;
                camDistM = 0;
                camSection = false;
                lanesJson = "";
            }
            source = "SIM(시나리오)";
        } else {
            speedKmh = realSpeedKmh;
            boolean isStopped = realSpeedKmh <= 2;
            // 3) Priority merge:
            // - Active AA route NEVER drops on a 15s wall-clock timer (holds last turn while stopped at red lights!).
            // - Only clears when route ends (aaLive=false) or after destination arrival hold (5s).
            boolean aaArrivedDone = aaDestArrived && aaDestArrivedAtMs > 0L && (now - aaDestArrivedAtMs) >= DEST_ARRIVE_HOLD_MS;
            boolean aaTbtActive = aaLive && !aaArrivedDone && (!"NONE".equals(aaDir) || aaTbtEv > 0);
            // - Stock navi fallback: guard against stale ghost TBT during AA Free Drive
            //   (max 120s while stopped, 45s while moving; ignore zero-distance non-DEST noise).
            long stockTbtLimitMs = isStopped ? 120000L : STOCK_TBT_MOVING_STALE_MS;
            boolean stockTbtFresh = stockTbtAgeMs >= 0L
                    && stockTbtAgeMs <= stockTbtLimitMs
                    && !"NONE".equals(stockTbtDir)
                    && (stockTbtDistM > 0 || "DEST".equals(stockTbtDir));
            source = "NONE";
            dir = "NONE";
            distM = 0;
            nextDir = "NONE";
            nextDistM = 0;
            thirdDir = "NONE";
            thirdDistM = 0;
            HudGuidanceEnhancer.TbtResult tr = guidanceEnhancer.tick(
                    now, aaTbtActive, aaDir, aaDistM, aaTbtEv, aaTbtSide, aaTbtExit,
                    aaTbtAng, aaTbtRoad, aaTbtCode, realSpeedKmh, aaDestArrived);
            if (tr.active) {
                source = "AA";
                dir = tr.dir;
                distM = tr.distM;
                tbtEv = tr.ev;
                tbtSide = tr.side;
                tbtExit = tr.exit;
                tbtAng = tr.ang;
                tbtRoad = tr.road;
                tbtCode = tr.code;
                if (aaTbtActive) {
                    nextDir = aaNextDir;
                    nextDistM = aaNextDistM;
                    thirdDir = aaThirdDir;
                    thirdDistM = aaThirdDistM;
                }
            } else if (stockTbtFresh) {
                source = "STOCK";
                dir = stockTbtDir;
                distM = stockTbtDistM;
                nextDir = stockNextDir;
                nextDistM = stockNextDistM;
                thirdDir = stockThirdDir;
                thirdDistM = stockThirdDistM;
            }

            // Lane guidance: emit only while route guidance is active (keeps Free Drive clean);
            // infer recommended lanes from stock MNSoft 0xF1 (+/-50m) when AA omits them.
            boolean hasActiveRoute = aaLive || tr.active || stockTbtFresh;
            boolean aaLanesActive = aaLive && !aaArrivedDone && aaLanesJson.length() > 2;
            boolean stockLanesActive = stockLanesAgeMs >= 0L
                    && (isStopped || stockLanesAgeMs <= 30000L)
                    && stockLanesJson.length() > 2;
            lanesJson = hasActiveRoute
                    ? HudGuidanceEnhancer.resolveLanesJson(
                            aaLive || tr.active, aaArrivedDone,
                            aaLanesActive ? aaLanesJson : "",
                            stockLanesActive ? stockLanesJson : "",
                            stockLanesDistM, stockLanesAgeMs,
                            dir, tbtEv, tbtSide, tbtAng, distM, realSpeedKmh)
                    : "";
            if ("NONE".equals(source) && lanesJson.length() > 2) {
                source = aaLanesActive ? "AA-LANE" : "STOCK-LANE";
            }

            // 4) Speed camera merges even during Wireless AA
            boolean camFresh = stockCamAgeMs >= 0L && stockCamAgeMs <= STALE_MS;
            camLimit = camFresh ? stockCamLimit : 0;
            camDistM = camFresh ? stockCamDistM : 0;
            camSection = camFresh && stockCamSection;
            if (camLimit <= 0 && cachedSpdLimit > 0) {
                camLimit = cachedSpdLimit;
                if (cachedWarnZone != null) {
                    String wz = cachedWarnZone.toUpperCase(Locale.US);
                    if (wz.contains("SECTION") || cachedWarnZone.contains("구간")) {
                        camSection = true;
                    }
                }
            }
        }

        if (curSimMode == SIM_OFF) {
            if (lanesJson.length() > 2 && !lanesJson.equals(lastLoggedLanes)) {
                lastLoggedLanes = lanesJson;
                logLaneGuidance(source, lanesJson);
            } else if (lanesJson.length() == 0) {
                lastLoggedLanes = "";
            }
        }

        lastSpeed = speedKmh;
        lastSource = source;
        lastDir = dir;
        lastDistM = distM;
        lastNextDir = nextDir;
        lastNextDistM = nextDistM;
        lastThirdDir = thirdDir;
        lastThirdDistM = thirdDistM;
        lastCamLimit = camLimit;
        lastCamDistM = camDistM;
        lastCamSection = camSection;
        lastLanesJson = lanesJson;

        float gpsSpeedKmh = -1f;
        if (curSimMode == SIM_OFF) {
            try {
                gpsSpeedKmh = SpeedCalibrator.get(this).getFreshGpsSpeedKmh();
            } catch (Throwable ignored) {
            }
        }
        sender.sendTelemetry(speedKmh, dir, distM, camLimit, camDistM, camSection, lanesJson,
                vehTurnSignal, vehBcwLeft, vehBcwRight, nextDir, nextDistM, thirdDir, thirdDistM,
                tbtEv, tbtSide, tbtExit, tbtAng, tbtRoad, tbtCode,
                vehEvBattPct, vehEvRangeKm, vehRegenLv, vehIPedal,
                vehSccOn, vehSccSet, vehLfaOn, vehHoldState,
                aaLive ? aaEtaText : "", aaLive ? aaTripMeters : 0, vehGear, gpsSpeedKmh);

        if (sender.isUsbConnected() || curSimMode != SIM_OFF) {
            int clampedHz = Math.max(HudSender.MIN_HZ, Math.min(HudSender.MAX_HZ, cfg.hz));
            return Math.max(50L, 1000L / clampedHz);
        }
        return 500L;
    }

    private static float lerp(float a, float b, float t) {
        if (t <= 0f) {
            return a;
        }
        if (t >= 1f) {
            return b;
        }
        return a + (b - a) * t;
    }

    private void pollVehicleHud() {
        IBinder v = AbstractC0024g.n("casper.ev.open.vehicle");
        if (v == null) {
            stockTbtAgeMs = -1L;
            stockCamAgeMs = -1L;
            stockLanesAgeMs = -1L;
            stockLanesDistM = -1;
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
                    } else if ("nextDir".equals(k)) {
                        stockNextDir = val.length() > 0 ? val : "NONE";
                    } else if ("nextDistM".equals(k)) {
                        stockNextDistM = parseIntSafe(val, 0);
                    } else if ("thirdDir".equals(k)) {
                        stockThirdDir = val.length() > 0 ? val : "NONE";
                    } else if ("thirdDistM".equals(k)) {
                        stockThirdDistM = parseIntSafe(val, 0);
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
                    } else if ("lanesDistM".equals(k)) {
                        stockLanesDistM = parseIntSafe(val, -1);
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
                    } else if ("evRangeKm".equals(k) || "range".equals(k)) {
                        int rk = parseIntSafe(val, -1);
                        if (rk >= 0 && rk < 2000) {
                            vehEvRangeKm = rk;
                        }
                    } else if ("mDisplaySoc".equals(k)) {
                        int rawSoc = parseIntSafe(val, -1);
                        if (rawSoc >= 0 && rawSoc <= 200) {
                            vehEvBattPct = Math.round(rawSoc / 2.0f);
                        }
                    } else if ("regenLv".equals(k)) {
                        int rl = parseIntSafe(val, -1);
                        if (rl >= 0 && rl <= 3) {
                            vehRegenLv = rl;
                        }
                    } else if ("iPedal".equals(k)) {
                        vehIPedal = "1".equals(val) || "true".equalsIgnoreCase(val);
                    } else if ("sccOn".equals(k)) {
                        vehSccOn = "1".equals(val) || "true".equalsIgnoreCase(val);
                    } else if ("sccSet".equals(k)) {
                        int ss = parseIntSafe(val, 0);
                        if (ss >= 20 && ss <= 200) {
                            vehSccSet = ss;
                        }
                    } else if ("lfaOn".equals(k)) {
                        vehLfaOn = "1".equals(val) || "true".equalsIgnoreCase(val);
                    } else if ("hold".equals(k)) {
                        vehHoldState = val;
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
