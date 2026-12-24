package hmgapi.mods.wireless;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.usb.UsbDevice;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.SystemClock;
import hmgapi.hook.Car;
import hmgapi.hook.Cluster;
import hmgapi.hook.LoadedApp;
import hmgapi.hook.MethodHook;
import hmgapi.hook.ModContext;
import hmgapi.hook.ModEntry;
import hmgapi.hook.Points;
import hmgapi.mods.wireless.AaTurns;
import java.lang.reflect.InvocationTargetException;
import java.util.Map;
import java.util.WeakHashMap;

/* loaded from: classes.dex */
public final class Wireless extends ModEntry {
    static final String BT_ATTACHED = "cs.evlink.cpwl.BT_ATTACHED";
    static final String BT_DETACHED = "cs.evlink.cpwl.BT_DETACHED";
    static final String CP_RESET = "cs.evlink.cpwl.CP_RESET";
    static final String DIPO = "com.daudio.app.dipo";
    static final String GAL_SERVICE = "com.google.android.projection.service.GalReceiverService";
    static final String GPM = "com.google.android.projection.sink";
    static final String IAP2 = "com.tcc.iap2server";
    static final String IAP2_CONNECT_FAIL = "com.tcc.iap2.connectedfail";
    static final int LINK_RETRIES = 3;
    static final long LINK_RETRY_DELAY_MS = 1500;
    static final long LINK_WINDOW_MS = 120000;
    static final String NAVIGATION = "com.mnsoft.navi";
    static final String[] NAVI_TBT = {"update_tbt_info", "update_tbt_sub_info", "update_tbt_sub_info_b", "update_tbt_sub_info2", "update_tbt_sub_info2_b", "update_tbt_sub_info_2c", "update_remain_dis", "update_tp_crossroad_name", "update_tp_destination_name", "update_tp_turn_list", "update_tp_turn_list_new", "update_tp_lane_info", "update_lane_info"};
    static final ThreadLocal<Boolean> REPLAYING = new ThreadLocal<>();
    static final String USB_CARPLAY = "android.hardware.usb.action.CARPLAY_DEVICE_ATTACHED";
    static final int USB_CLASS_COMM = 2;
    static final int USB_CLASS_HUB = 9;
    static final int USB_CLASS_MASS_STORAGE = 8;
    static final int USB_CLASS_CDC_DATA = 10;
    static final int S9_HUD_VID = 0x1D6B;
    static final int S9_HUD_PID = 0x0104;
    static final String USB_DIGITAL_AUDIO = "android.hardware.usb.action.DIGITAL_AUDIO_DEVICE_ATTACHED";
    static volatile int btComponent;
    static volatile String btSerial;
    static boolean linkRestartPending;
    static int linkRetries;
    static long linkWindowStart;
    private static Handler replayHandler;

    public void appLoaded(ModContext modContext, LoadedApp loadedApp) {
        if (NAVIGATION.equals(loadedApp.packageName)) {
            navigation(modContext, loadedApp);
        }
        if (IAP2.equals(loadedApp.packageName)) {
            iap2(modContext, loadedApp);
        }
        if (GPM.equals(loadedApp.packageName) && modContext.settingBoolean("usb_drives", true)) {
            usbDrives(modContext, loadedApp);
        }
        if (GPM.equals(loadedApp.packageName) && modContext.settingBoolean("tbt", true)) {
            gpmTurnByTurn(modContext, loadedApp);
        }
        if (GPM.equals(loadedApp.packageName)) {
            try {
                UsbCarPlayFirst.install(modContext, loadedApp);
            } catch (Throwable th) {
                modContext.error("USB CarPlay first", th);
            }
        }
        if (DIPO.equals(loadedApp.packageName)) {
            if (modContext.settingBoolean("tbt", true) || modContext.settingBoolean("bridge", true) || modContext.settingBoolean("audio", true)) {
                dipo(modContext, loadedApp);
            }
        }
    }

    private void dipo(ModContext modContext, LoadedApp loadedApp) {
        try {
            modContext.appPart(loadedApp, "hmgapi.mods.wireless.dipo.Dipo").getMethod("start", ModContext.class, LoadedApp.class).invoke(null, modContext, loadedApp);
        } catch (Throwable th) {
            th = th;
            if (th instanceof InvocationTargetException) {
                th = th.getCause();
            }
            modContext.error("DiPO part", th);
        }
    }

    static synchronized Handler replayHandler() {
        Handler handler;
        synchronized (Wireless.class) {
            if (replayHandler == null) {
                HandlerThread handlerThread = new HandlerThread("hmgapi-navi-replay");
                handlerThread.start();
                replayHandler = new Handler(handlerThread.getLooper());
            }
            handler = replayHandler;
        }
        return handler;
    }

    private void navigation(ModContext modContext, final LoadedApp loadedApp) {
        if (modContext.settingBoolean("tbt", true)) {
            TrapBar tb = null;
            try {
                tb = TrapBar.install(modContext, loadedApp);
            } catch (Throwable th) {
                modContext.error("turn bar", th);
            }
            final TrapBar trapBar = tb;
            MethodHook methodHook = new MethodHook() { // from class: hmgapi.mods.wireless.Wireless.1
                protected void beforeHookedMethod(MethodHook.Param param) {
                    if (Wireless.REPLAYING.get() != null) {
                        return;
                    }
                    boolean phoneGuiding = Car.phoneGuiding(loadedApp.context);
                    try {
                        if (param.args != null && param.args.length >= Wireless.USB_CLASS_HUB && (param.args[7] instanceof Float)) {
                            Integer num = 0;
                            if (num.equals(param.args[Wireless.USB_CLASS_MASS_STORAGE])) {
                                Heading.fromNavigation(loadedApp.context, ((Float) param.args[7]).floatValue());
                            }
                        }
                    } catch (Throwable unused) {
                    }
                    if (phoneGuiding) {
                        param.setResult((Object) null);
                    }
                    TrapBar trapBar2 = trapBar;
                    if (trapBar2 != null) {
                        try {
                            trapBar2.check(phoneGuiding);
                        } catch (Throwable unused2) {
                        }
                    }
                }
            };
            for (String str : NAVI_TBT) {
                modContext.hook((ClassLoader) null, "framework.navigation_cluster." + str, methodHook);
            }
            modContext.log("navigation: turn-by-turn yields to the phone in " + loadedApp.processName);
        }
    }

    private void iap2(final ModContext modContext, LoadedApp loadedApp) {
        final ClassLoader classLoader = loadedApp.classLoader;
        if (modContext.settingBoolean("tbt", true)) {
            modContext.hook(classLoader, "iap2.init_info.check_supports_features", new MethodHook() { // from class: hmgapi.mods.wireless.Wireless.2
                protected void afterHookedMethod(MethodHook.Param param) {
                    try {
                        Points.field(classLoader, "iap2.init_info.route_guidance").setInt(null, 1);
                    } catch (Exception e) {
                        modContext.error("route guidance flag", e);
                    }
                }
            });
        }
        if (modContext.settingBoolean("bridge", true)) {
            modContext.hook(classLoader, "iap2.service.on_create", new MethodHook() { // from class: hmgapi.mods.wireless.Wireless.3
                protected void afterHookedMethod(MethodHook.Param param) {
                    final Object obj = param.thisObject;
                    Context context = (Context) obj;
                    context.registerReceiver(new BroadcastReceiver() { // from class: hmgapi.mods.wireless.Wireless.3.1
                        @Override // android.content.BroadcastReceiver
                        public void onReceive(Context context2, Intent intent) {
                            try {
                                Wireless.linkFailed(modContext, classLoader, obj, intent);
                            } catch (Throwable th) {
                                modContext.error("bridge: iAP2 link failure", th);
                            }
                        }
                    }, new IntentFilter(Wireless.IAP2_CONNECT_FAIL));
                    IntentFilter intentFilter = new IntentFilter();
                    intentFilter.addAction(Wireless.BT_ATTACHED);
                    intentFilter.addAction(Wireless.BT_DETACHED);
                    context.registerReceiver(new BroadcastReceiver() { // from class: hmgapi.mods.wireless.Wireless.3.2
                        @Override // android.content.BroadcastReceiver
                        public void onReceive(Context context2, Intent intent) {
                            try {
                                if (Wireless.BT_ATTACHED.equals(intent.getAction())) {
                                    Wireless.btAttach(modContext, classLoader, obj, intent);
                                } else {
                                    Wireless.stopBt(modContext, classLoader, obj, "detach");
                                }
                            } catch (Throwable th) {
                                modContext.error("bridge " + intent.getAction(), th);
                            }
                        }
                    }, intentFilter, "android.permission.BLUETOOTH_PRIVILEGED", null);
                    modContext.log("bridge: iAP2 listens for DiPO's Bluetooth sessions");
                }
            });
            modContext.hook(classLoader, "iap2.service_receiver.on_receive", new MethodHook() { // from class: hmgapi.mods.wireless.Wireless.4
                protected void beforeHookedMethod(MethodHook.Param param) {
                    Intent intent = (Intent) param.args[1];
                    String action = intent == null ? null : intent.getAction();
                    if (Wireless.USB_CARPLAY.equals(action) || Wireless.USB_DIGITAL_AUDIO.equals(action)) {
                        try {
                            ModContext modContext2 = modContext;
                            ClassLoader classLoader2 = classLoader;
                            Wireless.stopBt(modContext2, classLoader2, Points.get(classLoader2, "iap2.service_receiver.service", param.thisObject), "usb attach");
                        } catch (Throwable th) {
                            modContext.error("bridge: usb attach", th);
                        }
                    }
                }
            });
        }
    }

    static void btAttach(ModContext modContext, ClassLoader classLoader, Object obj, Intent intent) {
        int i = 4;
        int intExtra = intent.getIntExtra("component", 4);
        if (intExtra >= LINK_RETRIES && intExtra <= 5) {
            i = intExtra;
        }
        String stringExtra = intent.getStringExtra("serial");
        if (btComponent == 0 && Boolean.TRUE.equals(Points.call(classLoader, "iap2.service.is_connected", (Object) null, new Object[0]))) {
            modContext.log("bridge: attach ignored, another iAP2 session is up (component " + Points.call(classLoader, "iap2.service.get_component", (Object) null, new Object[0]) + ")");
            return;
        }
        stopBt(modContext, classLoader, obj, "re-attach");
        btComponent = i;
        btSerial = stringExtra;
        Points.call(classLoader, "iap2.service.set_device_serial", obj, new Object[]{stringExtra});
        Points.call(classLoader, "iap2.service.receive_connect", obj, new Object[]{Integer.valueOf(i)});
        modContext.log("bridge: Bluetooth iAP2 session requested, component " + i + " serial " + stringExtra);
    }

    static void linkFailed(final ModContext modContext, final ClassLoader classLoader, final Object obj, Intent intent) {
        final int i = btComponent;
        final String str = btSerial;
        if (i == 0) {
            return;
        }
        long elapsedRealtime = SystemClock.elapsedRealtime();
        synchronized (Wireless.class) {
            if (linkRestartPending) {
                return;
            }
            if (elapsedRealtime - linkWindowStart > LINK_WINDOW_MS) {
                linkWindowStart = elapsedRealtime;
                linkRetries = 0;
            }
            int i2 = linkRetries + 1;
            linkRetries = i2;
            if (i2 <= LINK_RETRIES) {
                linkRestartPending = true;
                modContext.log("bridge: iAP2 link failed (component " + i + "), restarting the session (" + linkRetries + "/3)");
                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: hmgapi.mods.wireless.Wireless.5
                    @Override // java.lang.Runnable
                    public void run() {
                        synchronized (Wireless.class) {
                            Wireless.linkRestartPending = false;
                        }
                        try {
                            if (Wireless.btComponent != i) {
                                return;
                            }
                            Wireless.stopBt(modContext, classLoader, obj, "link failure");
                            Wireless.btComponent = i;
                            Wireless.btSerial = str;
                            Points.call(classLoader, "iap2.service.set_device_serial", obj, new Object[]{str});
                            Points.call(classLoader, "iap2.service.receive_connect", obj, new Object[]{Integer.valueOf(i)});
                            modContext.log("bridge: iAP2 session restarted, component " + i);
                        } catch (Throwable th) {
                            modContext.error("bridge: iAP2 session restart", th);
                        }
                    }
                }, LINK_RETRY_DELAY_MS);
                return;
            }
            if (i2 == 4) {
                modContext.log("bridge: iAP2 link failed again, no more restarts for now (component " + i + ")");
                if (i == 5 && (obj instanceof Context)) {
                    try {
                        ((Context) obj).sendBroadcast(new Intent(CP_RESET).putExtra("why", "iAP2 link failed 3 restarts"));
                        modContext.log("bridge: CarPlay session reconnect asked (stock-style recovery)");
                    } catch (Throwable th) {
                        modContext.error("bridge: CarPlay session reconnect", th);
                    }
                }
            }
        }
    }

    static void stopBt(ModContext modContext, ClassLoader classLoader, Object obj, String str) {
        int i = btComponent;
        if (i == 0) {
            return;
        }
        btComponent = 0;
        Points.call(classLoader, "iap2.service.set_device_serial", obj, new Object[]{null});
        Points.call(classLoader, "iap2.service.receive_disconnect", obj, new Object[]{Integer.valueOf(i)});
        modContext.log("bridge: Bluetooth iAP2 session stopped, component " + i + " (" + str + ")");
    }

    private void gpmTurnByTurn(ModContext modContext, LoadedApp loadedApp) {
        final ClassLoader classLoader = loadedApp.classLoader;
        if (Car.stepOfSpec() >= 999) {
            modContext.log("Android Auto: stepofspec is 999 or more, GPM's own turn-by-turn runs (HMG-API's stays off)");
            return;
        }
        modContext.nativePatch(loadedApp, "libautoreceiver_infobank.so");
        modContext.hook(classLoader, "gpm.navigation_status.init", new MethodHook() { // from class: hmgapi.mods.wireless.Wireless.6
            protected void beforeHookedMethod(MethodHook.Param param) {
                if (param.args[Wireless.LINK_RETRIES] == Points.get(classLoader, "gpm.cluster_type.image", (Object) null)) {
                    param.args[Wireless.LINK_RETRIES] = Points.get(classLoader, "gpm.cluster_type.enum", (Object) null);
                }
            }
        });
        WeakHashMap weakHashMap = new WeakHashMap();
        HandlerThread handlerThread = new HandlerThread("hmgapi-aa-tbt");
        handlerThread.start();
        Handler handler = new Handler(handlerThread.getLooper());
        modContext.hook(classLoader, "gpm.navigation_status.next_turn", new C1OnTurns(handler, weakHashMap, loadedApp, modContext, classLoader) {
            @Override
            void run(AaTbt aaTbt, Object[] objArr) {
                aaTbt.nextTurn((String) objArr[0], ((Integer) objArr[1]).intValue(), ((Integer) objArr[2]).intValue(), ((Integer) objArr[4]).intValue(), ((Integer) objArr[5]).intValue());
            }
        });
        modContext.hook(classLoader, "gpm.navigation_status.next_turn_distance", new C1OnTurns(handler, weakHashMap, loadedApp, modContext, classLoader) {
            @Override
            void run(AaTbt aaTbt, Object[] objArr) {
                aaTbt.nextTurnDistance(((Integer) objArr[0]).intValue(), ((Integer) objArr[1]).intValue(), ((Integer) objArr[2]).intValue(), ((Integer) objArr[Wireless.LINK_RETRIES]).intValue());
            }
        });
        modContext.hook(classLoader, "gpm.navigation_status.status", new C1OnTurns(handler, weakHashMap, loadedApp, modContext, classLoader) {
            @Override
            void run(AaTbt aaTbt, Object[] objArr) {
                aaTbt.status(((Integer) objArr[0]).intValue());
            }
        });
        modContext.hook(classLoader, "gpm.receiver.send_navigation_focus", new C1OnTurns(handler, weakHashMap, loadedApp, modContext, classLoader) {
            @Override
            void run(AaTbt aaTbt, Object[] objArr) {
                if (objArr[0].equals(Points.get(this.val$cl, "gpm.receiver.focus_native", (Object) null))) {
                    aaTbt.stop();
                } else {
                    aaTbt.focusPhone();
                }
            }

            @Override
            protected void afterHookedMethod(MethodHook.Param param) {
                post(param.thisObject, false, (Object[]) param.args.clone());
            }
        });
        modContext.hook(classLoader, "gpm.receiver.destroy", new C1OnTurns(handler, weakHashMap, loadedApp, modContext, classLoader) {
            @Override
            protected void afterHookedMethod(MethodHook.Param param) {
            }

            @Override
            void run(AaTbt aaTbt, Object[] objArr) {
                aaTbt.end();
                synchronized (this.val$turns) {
                    this.val$turns.values().remove(aaTbt);
                }
            }

            protected void beforeHookedMethod(MethodHook.Param param) {
                post(param.thisObject, false, new Object[0]);
            }
        });
    }

    /* renamed from: hmgapi.mods.wireless.Wireless$1OnTurns, reason: invalid class name */
    abstract class C1OnTurns extends MethodHook {
        final /* synthetic */ LoadedApp val$app;
        final /* synthetic */ ClassLoader val$cl;
        final /* synthetic */ Handler val$handler;
        final /* synthetic */ ModContext val$mod;
        final /* synthetic */ Map val$turns;

        abstract void run(AaTbt aaTbt, Object[] objArr);

        C1OnTurns(Handler handler, Map map, LoadedApp loadedApp, ModContext modContext, ClassLoader classLoader) {
            this.val$handler = handler;
            this.val$turns = map;
            this.val$app = loadedApp;
            this.val$mod = modContext;
            this.val$cl = classLoader;
        }

        void post(final Object obj, final boolean z, final Object[] objArr) {
            this.val$handler.post(new Runnable() { // from class: hmgapi.mods.wireless.Wireless.1OnTurns.1
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        synchronized (C1OnTurns.this.val$turns) {
                            AaTbt aaTbt = (AaTbt) C1OnTurns.this.val$turns.get(obj);
                            if (aaTbt == null && z) {
                                Cluster of = Cluster.of(C1OnTurns.this.val$app.context);
                                if (of == null) {
                                    return;
                                }
                                Map map = C1OnTurns.this.val$turns;
                                Object obj2 = obj;
                                AaTbt make = AaTurnsFit.make(true, true, C1OnTurns.this.val$app.context, of, C1OnTurns.this.val$handler, new AaTurns.Sink() { // from class: hmgapi.mods.wireless.Wireless.1OnTurns.1.1
                                    int n;

                                    @Override // hmgapi.mods.wireless.AaTurns.Sink
                                    public void line(String str) {
                                        int i = this.n + 1;
                                        this.n = i;
                                        if (i <= 300) {
                                            C1OnTurns.this.val$mod.log(str);
                                        }
                                    }
                                });
                                map.put(obj2, make);
                                C1OnTurns.this.val$mod.log("Android Auto: turn-by-turn to the cluster for this connection");
                                aaTbt = make;
                            }
                            if (aaTbt != null) {
                                C1OnTurns.this.run(aaTbt, objArr);
                            }
                        }
                    } catch (Throwable th) {
                        C1OnTurns.this.val$mod.error("Android Auto turn-by-turn", th);
                    }
                }
            });
        }

        protected void afterHookedMethod(MethodHook.Param param) {
            post(Points.get(this.val$cl, "gpm.navigation_status.receiver", param.thisObject), true, (Object[]) param.args.clone());
        }
    }

    private void usbDrives(final ModContext modContext, LoadedApp loadedApp) {
        modContext.hook((ClassLoader) null, "framework.context_impl.start_service", new MethodHook() { // from class: hmgapi.mods.wireless.Wireless.12
            protected void beforeHookedMethod(MethodHook.Param param) {
                Intent intent = (Intent) param.args[0];
                ComponentName component = intent == null ? null : intent.getComponent();
                if (component != null && Wireless.GAL_SERVICE.equals(component.getClassName()) && intent.getIntExtra("startMode", -1) == 1) {
                    UsbDevice usbDevice = (UsbDevice) intent.getParcelableExtra("device");
                    if (Wireless.notPhone(usbDevice)) {
                        param.setResult((Object) null);
                        modContext.log("USB drive or hub (" + usbDevice.getDeviceName() + "), not starting wired Android Auto");
                    }
                }
            }
        });
        modContext.log("USB drive hook in " + loadedApp.processName);
    }

    static boolean isHudModeEnabled() {
        java.io.BufferedReader br = null;
        try {
            java.io.File flag = new java.io.File("/data/data/casper.ev.open.app/files/hud-mode.flag");
            if (!flag.canRead()) {
                return true;
            }
            br = new java.io.BufferedReader(new java.io.FileReader(flag));
            String line = br.readLine();
            if (line != null && line.trim().startsWith("0")) {
                return false;
            }
        } catch (Throwable ignored) {
        } finally {
            if (br != null) {
                try {
                    br.close();
                } catch (Throwable ignored) {
                }
            }
        }
        return true;
    }

    static boolean notPhone(UsbDevice usbDevice) {
        if (usbDevice == null) {
            return false;
        }
        boolean hudOn = isHudModeEnabled();
        // When HUD mode is ON, block dedicated Casper-S9-HUD pure ACM serial gadget from launching wired AA
        if (hudOn && usbDevice.getVendorId() == S9_HUD_VID && usbDevice.getProductId() == S9_HUD_PID) {
            return true;
        }
        if (usbDevice.getInterfaceCount() == 0) {
            return false;
        }
        for (int i = 0; i < usbDevice.getInterfaceCount(); i++) {
            int interfaceClass = usbDevice.getInterface(i).getInterfaceClass();
            if (hudOn) {
                if (interfaceClass != USB_CLASS_MASS_STORAGE
                        && interfaceClass != USB_CLASS_HUB
                        && interfaceClass != USB_CLASS_COMM
                        && interfaceClass != USB_CLASS_CDC_DATA) {
                    return false;
                }
            } else {
                if (interfaceClass != USB_CLASS_MASS_STORAGE && interfaceClass != USB_CLASS_HUB) {
                    return false;
                }
            }
        }
        return true;
    }
}
