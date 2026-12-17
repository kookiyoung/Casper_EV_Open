package hmgapi.mods.wireless.dipo;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import com.broadcom.bt.hfdevice.hfbtcm.HfDeviceBTCMManager;
import com.tcc.iap2.IIap2Listener;
import com.tcc.iap2.IIap2Service;
import com.tcc.iap2.Iap2ListenerInfo;
import com.tcc.iap2.Iap2NotiMsg;
import hmgapi.hook.Car;
import hmgapi.hook.Cluster;
import hmgapi.hook.LoadedApp;
import hmgapi.hook.MethodHook;
import hmgapi.hook.ModContext;
import hmgapi.hook.Points;
import java.lang.reflect.Method;

/* loaded from: classes.dex */
public final class Dipo {
    static final String CP_FIRST_CONNECTED = "com.android.app.PhoneProjection.CP_FIRST_CONNECTED";
    static final String DIPO_ODEX = "/system/app/HKMC_DiPO.odex";
    static final String DIPO_ODEX_MD5 = "bbda8ef8d0847cfb477d9725e12075a2";
    static final String IAP2_ACTION = "com.remote.service.IAP2SERVICE";
    static final int LISTENER_ROUTE_GUIDANCE = 4096;
    static final int RG_LANES = 122;
    static final int RG_MANEUVER = 121;
    static final int RG_UPDATE = 120;
    static LoadedApp app;
    static boolean bridge;
    static volatile IIap2Service iap2;
    static ModContext mod;
    static RgListener rg;
    static boolean tbt;
    static CpTurns turns;
    static Handler turnsHandler;
    static final String[] RG_COMPONENTS = {"RouteGuidanceComponent0"};
    static final ThreadLocal<Boolean> OWN = new ThreadLocal<>();
    static final ThreadLocal<String> SESSION = new ThreadLocal<>();
    static final ThreadLocal<Boolean> NO_ADDRESS = new ThreadLocal<>();

    private Dipo() {
    }

    static void log(String str) {
        mod.log(str);
    }

    static void error(String str, Throwable th) {
        mod.error(str, th);
    }

    public static void start(ModContext modContext, LoadedApp loadedApp) {
        mod = modContext;
        app = loadedApp;
        tbt = modContext.settingBoolean("tbt", true);
        boolean z = modContext.settingBoolean("bridge", true);
        bridge = z;
        if (z) {
            modContext.nativePatch(loadedApp, "libCarPlayCore.so");
        }
        if (modContext.settingBoolean("audio", true)) {
            modContext.nativePatch(loadedApp, "libCarPlayAudio.so");
            modContext.nativePatch(loadedApp, "libCarPlayUtils.so");
        }
        if (tbt) {
            turnByTurn();
        }
        if (bridge) {
            bridge();
        }
        if (tbt || bridge) {
            log("DiPO: iAP2 server ".concat(loadedApp.context.bindService(new Intent(IAP2_ACTION), new ServiceConnection() { // from class: hmgapi.mods.wireless.dipo.Dipo.1
                @Override // android.content.ServiceConnection
                public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
                    IIap2Service asInterface = IIap2Service.Stub.asInterface(iBinder);
                    Dipo.iap2 = asInterface;
                    if (Dipo.tbt) {
                        Dipo.registerRouteGuidance(asInterface);
                    }
                    if (Dipo.bridge) {
                        Bridge.onIap2Bound(asInterface);
                    }
                }

                @Override // android.content.ServiceConnection
                public void onServiceDisconnected(ComponentName componentName) {
                    Dipo.iap2 = null;
                    Dipo.log("DiPO: iAP2 server gone");
                }
            }, 1) ? "binding" : "can't be bound"));
        }
    }

    private static void turnByTurn() {
        if (Car.stepOfSpec() >= 999) {
            log("CarPlay: stepofspec is 999 or more, DiPO's own turn-by-turn runs (HMG-API's stays off)");
            tbt = false;
            return;
        }
        Cluster of = Cluster.of(app.context);
        if (of == null) {
            tbt = false;
            return;
        }
        HandlerThread handlerThread = new HandlerThread("hmgapi-cp-tbt");
        handlerThread.start();
        turnsHandler = new Handler(handlerThread.getLooper());
        turns = new CpTurns(app.context, of, new Runnable() { // from class: hmgapi.mods.wireless.dipo.Dipo.2
            @Override // java.lang.Runnable
            public void run() {
                Dipo.restartRouteGuidance();
            }
        });
        rg = new RgListener();
        mod.hook(app.classLoader, "dipo.iap2_proxy.stop_route_guidance", new MethodHook() { // from class: hmgapi.mods.wireless.dipo.Dipo.3
            protected void beforeHookedMethod(MethodHook.Param param) {
                if (Dipo.OWN.get() != null) {
                    return;
                }
                Dipo.post(new Runnable() { // from class: hmgapi.mods.wireless.dipo.Dipo.3.1
                    @Override // java.lang.Runnable
                    public void run() {
                        Dipo.turns.stop();
                    }
                });
            }
        });
        log("CarPlay: turn-by-turn to the cluster (HMG-API's route guidance listener)");
    }

    static void post(final Runnable runnable) {
        turnsHandler.post(new Runnable() { // from class: hmgapi.mods.wireless.dipo.Dipo.4
            @Override // java.lang.Runnable
            public void run() {
                try {
                    runnable.run();
                } catch (Throwable th) {
                    Dipo.error("CarPlay turn-by-turn", th);
                }
            }
        });
    }

    static void registerRouteGuidance(IIap2Service iIap2Service) {
        try {
            Iap2ListenerInfo iap2ListenerInfo = new Iap2ListenerInfo();
            iap2ListenerInfo.onSetSupportType(LISTENER_ROUTE_GUIDANCE);
            iap2ListenerInfo.onSetListenerName("HMGAPI_RG");
            log("CarPlay: Iap2SvcInit(HMGAPI_RG, 0x1000) = " + iIap2Service.Iap2SvcInit(rg, iap2ListenerInfo));
        } catch (Throwable th) {
            error("CarPlay: route guidance listener", th);
        }
    }

    static void restartRouteGuidance() {
        IIap2Service iIap2Service = iap2;
        if (iIap2Service == null) {
            return;
        }
        ThreadLocal<Boolean> threadLocal = OWN;
        threadLocal.set(Boolean.TRUE);
        try {
            String[] strArr = RG_COMPONENTS;
            iIap2Service.Iap2SvcStopRouteGuidanceUpdate(strArr);
            Thread.sleep(200L);
            iIap2Service.Iap2SvcStartRouteGuidanceUpdate(strArr, true, true);
            threadLocal.remove();
        } catch (Throwable unused) {
            OWN.remove();
        }
    }

    static final class RgListener extends IIap2Listener.Stub {
        public void connected(int i, String str) {
        }

        RgListener() {
        }

        public void disconnected(int i) {
            if (i != 2) {
                if (Dipo.bridge && Bridge.dipoIgnoreDisconnect(i)) {
                    return;
                }
                Dipo.post(new Runnable() { // from class: hmgapi.mods.wireless.dipo.Dipo.RgListener.1
                    @Override // java.lang.Runnable
                    public void run() {
                        Dipo.turns.disconnected();
                    }
                });
            }
        }

        public void notify(final int i, int i2, int i3, final Iap2NotiMsg iap2NotiMsg) {
            if ((i == Dipo.RG_UPDATE || i == Dipo.RG_MANEUVER || i == Dipo.RG_LANES) && iap2NotiMsg != null) {
                Dipo.post(new Runnable() { // from class: hmgapi.mods.wireless.dipo.Dipo.RgListener.2
                    @Override // java.lang.Runnable
                    public void run() {
                        int i4 = i;
                        if (i4 == Dipo.RG_UPDATE) {
                            Dipo.turns.routeGuidance(iap2NotiMsg);
                        } else if (i4 == Dipo.RG_MANEUVER) {
                            Dipo.turns.maneuver(iap2NotiMsg);
                        } else {
                            Dipo.turns.lanes(iap2NotiMsg);
                        }
                    }
                });
            }
        }
    }

    private static void bridge() {
        final ClassLoader classLoader = app.classLoader;
        Bridge.cl = classLoader;
        Bridge.context = app.context;
        Bridge.installReset(app.context);
        mod.hook(classLoader, "dipo.btcm.register_listener", new MethodHook() { // from class: hmgapi.mods.wireless.dipo.Dipo.5
            protected void afterHookedMethod(MethodHook.Param param) {
                if (Bridge.isOurs(param.args[0])) {
                    return;
                }
                Bridge.onBtcmReady((HfDeviceBTCMManager) param.thisObject);
            }
        });
        mod.hook(classLoader, "dipo.carplay.session_created", new MethodHook() { // from class: hmgapi.mods.wireless.dipo.Dipo.6
            protected void beforeHookedMethod(MethodHook.Param param) {
                Bridge.onCpSessionCreated(param.thisObject);
            }
        });
        mod.hook(classLoader, "dipo.carplay.session_started", new MethodHook() { // from class: hmgapi.mods.wireless.dipo.Dipo.7
            protected void beforeHookedMethod(MethodHook.Param param) {
                Bridge.onCpSessionStarted(((Integer) param.args[0]).intValue());
            }
        });
        mod.hook(classLoader, "dipo.carplay.session_finalized", new MethodHook() { // from class: hmgapi.mods.wireless.dipo.Dipo.8
            protected void beforeHookedMethod(MethodHook.Param param) {
                Bridge.onCpSessionFinalized(((Integer) param.args[0]).intValue());
            }
        });
        mod.hook(classLoader, "dipo.carplay.iap_message", new MethodHook() { // from class: hmgapi.mods.wireless.dipo.Dipo.9
            protected void beforeHookedMethod(MethodHook.Param param) {
                Bridge.onCpIapIn(param.thisObject, (byte[]) param.args[0], ((Integer) param.args[1]).intValue());
            }
        });
        mod.hook(classLoader, "dipo.utils.is_support_wireless_carplay", new MethodHook() { // from class: hmgapi.mods.wireless.dipo.Dipo.10
            protected void beforeHookedMethod(MethodHook.Param param) {
                param.setResult(false);
            }
        });
        mod.hook(classLoader, "dipo.iap2_listener.connected", new MethodHook() { // from class: hmgapi.mods.wireless.dipo.Dipo.11
            protected void beforeHookedMethod(MethodHook.Param param) {
                int intValue = ((Integer) param.args[0]).intValue();
                if (intValue != 5) {
                    if (intValue == 4) {
                        param.args[0] = 1;
                    }
                } else {
                    ClassLoader classLoader2 = classLoader;
                    Points.call(classLoader, "dipo.iap2.set_notify_on", (Object) null, new Object[]{Points.get(classLoader2, "dipo.iap2_client.manager", Points.get(classLoader2, "dipo.iap2_listener.owner", param.thisObject)), true});
                    param.setResult((Object) null);
                }
            }
        });
        mod.hook(classLoader, "dipo.iap2_listener.disconnected", new MethodHook() { // from class: hmgapi.mods.wireless.dipo.Dipo.12
            protected void beforeHookedMethod(MethodHook.Param param) {
                if (Bridge.dipoIgnoreDisconnect(((Integer) param.args[0]).intValue())) {
                    param.setResult((Object) null);
                }
            }
        });
        mod.hook(classLoader, "dipo.iap2_listener.notify", new MethodHook() { // from class: hmgapi.mods.wireless.dipo.Dipo.13
            protected void beforeHookedMethod(MethodHook.Param param) {
                if (Bridge.dipoDropNoti(((Integer) param.args[0]).intValue())) {
                    param.setResult((Object) null);
                }
            }
        });
        reconnectFix(classLoader);
        firstConnectNotice();
        if (mod.settingBoolean("hide_usb_osd", true)) {
            hideReadingUsbOsd(classLoader);
        }
        log("bridge: wireless CarPlay Bluetooth bridge in DiPO");
    }

    private static void hideReadingUsbOsd(ClassLoader classLoader) {
        String md5 = ModContext.md5(DIPO_ODEX);
        if (!DIPO_ODEX_MD5.equals(md5)) {
            log("bridge: reading-USB notice left on (DiPO build " + md5 + " isn't the one mapped)");
            return;
        }
        try {
            Method declaredMethod = classLoader.loadClass("com.daudio.app.dipo.k.d").getDeclaredMethod("lo", null);
            if (declaredMethod.getReturnType() != Void.TYPE) {
                throw new NoSuchMethodException("lo() isn't void");
            }
            hmgapi.hook.Bridge.hookMethod(declaredMethod, new MethodHook() { // from class: hmgapi.mods.wireless.dipo.Dipo.14
                protected void beforeHookedMethod(MethodHook.Param param) {
                    if (Dipo.mod.enabled()) {
                        param.setResult((Object) null);
                        Dipo.log("bridge: reading-USB notice skipped");
                    }
                }
            });
            log("bridge: reading-USB notice off");
        } catch (Throwable th) {
            error("bridge: reading-USB notice", th);
        }
    }

    private static void reconnectFix(ClassLoader classLoader) {
        mod.hook(classLoader, "dipo.session_listener.session_details", new MethodHook() { // from class: hmgapi.mods.wireless.dipo.Dipo.15
            protected void beforeHookedMethod(MethodHook.Param param) {
                Dipo.SESSION.set(param.args[0] == null ? null : (String) param.args[0]);
            }

            protected void afterHookedMethod(MethodHook.Param param) {
                Dipo.SESSION.remove();
                Dipo.NO_ADDRESS.remove();
            }
        });
        mod.hook(classLoader, "dipo.iap2.bt_address", new MethodHook() { // from class: hmgapi.mods.wireless.dipo.Dipo.16
            protected void afterHookedMethod(MethodHook.Param param) {
                String str = Dipo.SESSION.get();
                if (str == null || param.getResult() != null) {
                    return;
                }
                param.setResult(str);
                if (str.isEmpty()) {
                    Dipo.NO_ADDRESS.set(Boolean.TRUE);
                }
                StringBuilder sb = new StringBuilder("bridge: no iAP2 Bluetooth address on session details, using the session's (");
                if (str.isEmpty()) {
                    str = "none, keeping the stored one";
                }
                sb.append(str);
                sb.append(")");
                Dipo.log(sb.toString());
            }
        });
        mod.hook(classLoader, "dipo.bt.set_carplay_bt_address", new MethodHook() { // from class: hmgapi.mods.wireless.dipo.Dipo.17
            protected void beforeHookedMethod(MethodHook.Param param) {
                if (Dipo.NO_ADDRESS.get() != null) {
                    param.setResult((Object) null);
                }
            }
        });
    }

    private static void firstConnectNotice() {
        app.context.registerReceiver(new BroadcastReceiver() { // from class: hmgapi.mods.wireless.dipo.Dipo.18
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context, Intent intent) {
                String str = Bridge.sLastBtId;
                if (str == null) {
                    return;
                }
                try {
                    if (context.getSharedPreferences("pref_dipo", 0).edit().putBoolean(str, true).commit()) {
                        return;
                    }
                    Dipo.log("bridge: first-connect notice not saved for " + str);
                } catch (Throwable th) {
                    Dipo.error("bridge: first-connect notice", th);
                }
            }
        }, new IntentFilter(CP_FIRST_CONNECTED));
    }
}
