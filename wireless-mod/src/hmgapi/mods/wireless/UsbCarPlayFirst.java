package hmgapi.mods.wireless;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import hmgapi.hook.Bridge;
import hmgapi.hook.LoadedApp;
import hmgapi.hook.MethodHook;
import hmgapi.hook.ModContext;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.Locale;

/* loaded from: classes.dex */
final class UsbCarPlayFirst {
    static final int AOA_VENDOR = 6353;
    static final int APPLE_VENDOR = 1452;
    static final String MARK = "evl-usb-carplay";
    static final long POLL_MS = 1000;
    static Context ctx;
    static Handler h;
    static volatile Object[] heldArgs;
    static volatile Object heldExplorer;
    static volatile Method heldMethod;
    static ModContext mod;
    static volatile Object service;
    static final ThreadLocal<Boolean> REPLAY = new ThreadLocal<>();
    static final Runnable POLL = new Runnable() { // from class: hmgapi.mods.wireless.UsbCarPlayFirst.4
        @Override // java.lang.Runnable
        public void run() {
            if (UsbCarPlayFirst.heldArgs == null) {
                return;
            }
            if (UsbCarPlayFirst.usbCarPlay()) {
                UsbCarPlayFirst.mark(true);
                UsbCarPlayFirst.note(" USB CarPlay device came " + (SystemClock.elapsedRealtime() / UsbCarPlayFirst.POLL_MS) + " s after start-up, wireless Android Auto stays off");
                UsbCarPlayFirst.clearHeld();
                return;
            }
            if (SystemClock.elapsedRealtime() < UsbCarPlayFirst.waitMs() && UsbCarPlayFirst.mod.settingBoolean("usb_carplay_first", true)) {
                UsbCarPlayFirst.h.postDelayed(this, UsbCarPlayFirst.POLL_MS);
                return;
            }
            UsbCarPlayFirst.mark(false);
            Object obj = UsbCarPlayFirst.heldExplorer;
            Object[] objArr = UsbCarPlayFirst.heldArgs;
            Method method = UsbCarPlayFirst.heldMethod;
            UsbCarPlayFirst.clearHeld();
            UsbCarPlayFirst.note(" no USB CarPlay device by " + (SystemClock.elapsedRealtime() / UsbCarPlayFirst.POLL_MS) + " s, wireless Android Auto goes on");
            UsbCarPlayFirst.REPLAY.set(Boolean.TRUE);
            try {
                method.setAccessible(true);
                method.invoke(obj, objArr);
            } catch (Throwable th) {
                try {
                    UsbCarPlayFirst.mod.error("USB CarPlay first: wireless Android Auto start", th);
                } finally {
                    UsbCarPlayFirst.REPLAY.remove();
                }
            }
        }
    };

    private UsbCarPlayFirst() {
    }

    static void install(ModContext modContext, LoadedApp loadedApp) throws Exception {
        mod = modContext;
        ctx = loadedApp.context;
        h = new Handler(Looper.getMainLooper());
        ClassLoader classLoader = loadedApp.classLoader;
        Bridge.hookMethod(Class.forName("com.google.android.projection.protocol.WirelessExplorer", false, classLoader).getDeclaredMethod("sendStartRequestMessage", String.class), new MethodHook() { // from class: hmgapi.mods.wireless.UsbCarPlayFirst.1
            protected void beforeHookedMethod(MethodHook.Param param) {
                if (UsbCarPlayFirst.REPLAY.get() == null && UsbCarPlayFirst.mod.settingBoolean("usb_carplay_first", true)) {
                    try {
                        UsbCarPlayFirst.gate(param);
                    } catch (Throwable th) {
                        UsbCarPlayFirst.mod.error("USB CarPlay first", th);
                    }
                }
            }
        });
        Bridge.hookMethod(Class.forName("com.google.android.projection.service.GalReceiverService", false, classLoader).getDeclaredMethod("onCreate", null), new MethodHook() { // from class: hmgapi.mods.wireless.UsbCarPlayFirst.2
            protected void afterHookedMethod(MethodHook.Param param) {
                UsbCarPlayFirst.service = param.thisObject;
            }
        });
        ctx.registerReceiver(new BroadcastReceiver() { // from class: hmgapi.mods.wireless.UsbCarPlayFirst.3
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context, Intent intent) {
                try {
                    UsbCarPlayFirst.attached((UsbDevice) intent.getParcelableExtra("device"));
                } catch (Throwable th) {
                    UsbCarPlayFirst.mod.error("USB CarPlay first: attach", th);
                }
            }
        }, new IntentFilter("android.hardware.usb.action.USB_DEVICE_ATTACHED"));
        if (usbCarPlay()) {
            mark(true);
        }
        note("on in " + loadedApp.processName + " (mark " + marked() + ", wait " + (waitMs() / POLL_MS) + " s)");
    }

    static long waitMs() {
        return Math.max(0, Math.min(300, mod.settingInt("usb_carplay_wait", 90))) * POLL_MS;
    }

    static void gate(MethodHook.Param param) {
        String valueOf = (param.args == null || param.args.length <= 0) ? "?" : String.valueOf(param.args[0]);
        if (usbCarPlay()) {
            mark(true);
            param.setResult((Object) null);
            note(" USB CarPlay device present, wireless Android Auto for " + valueOf + " not started");
            return;
        }
        long elapsedRealtime = SystemClock.elapsedRealtime();
        long waitMs = waitMs();
        if ((marked() || "1".equals(prop("persist.sys.evl.usbpp", "0"))) && elapsedRealtime < waitMs) {
            boolean z = heldArgs == null;
            heldExplorer = param.thisObject;
            heldArgs = (Object[]) param.args.clone();
            heldMethod = (Method) param.method;
            param.setResult((Object) null);
            note(" wireless Android Auto for " + valueOf + " waits for the USB CarPlay device (" + ((waitMs - elapsedRealtime) / POLL_MS) + " s left)");
            if (z) {
                h.postDelayed(POLL, POLL_MS);
            }
        }
    }

    static void clearHeld() {
        heldExplorer = null;
        heldArgs = null;
        heldMethod = null;
    }

    static void attached(UsbDevice usbDevice) {
        if (projectionDevice(usbDevice) && mod.settingBoolean("usb_carplay_first", true)) {
            mark(true);
            if (heldArgs != null) {
                note(" USB CarPlay device " + usbDevice.getDeviceName() + " came, held wireless Android Auto dropped");
                clearHeld();
            }
            Object obj = service;
            String wirelessPhone = wirelessPhone(obj);
            if (obj == null || wirelessPhone == null) {
                return;
            }
            for (Method method : obj.getClass().getDeclaredMethods()) {
                if (method.getName().equals("requestByeByeMsg") && method.getParameterTypes().length == 2) {
                    try {
                        method.setAccessible(true);
                        method.invoke(obj, 1, 0L);
                        note(" USB CarPlay device " + usbDevice.getDeviceName() + " came, wireless Android Auto (" + wirelessPhone + ") ends for it");
                        return;
                    } catch (Throwable th) {
                        mod.error("USB CarPlay first: end wireless Android Auto", th);
                        return;
                    }
                }
            }
            note(" requestByeByeMsg not found, wireless Android Auto stays");
        }
    }

    static String wirelessPhone(Object obj) {
        if (obj == null) {
            return null;
        }
        try {
            for (Class<?> cls = obj.getClass(); cls != null; cls = cls.getSuperclass()) {
                for (Field field : cls.getDeclaredFields()) {
                    if (field.getName().equals("mWirelessExplorer")) {
                        field.setAccessible(true);
                        Object obj2 = field.get(obj);
                        if (obj2 == null) {
                            return null;
                        }
                        Method declaredMethod = obj2.getClass().getDeclaredMethod("getConnectedDevice", null);
                        declaredMethod.setAccessible(true);
                        String str = (String) declaredMethod.invoke(obj2, null);
                        if (str != null) {
                            if (str.length() >= 17) {
                                return str;
                            }
                        }
                        return null;
                    }
                }
            }
        } catch (Throwable th) {
            mod.error("USB CarPlay first: wireless phone", th);
        }
        return null;
    }

    static boolean isCasperHudAoaActive() {
        try {
            File mark = new File("/data/data/casper.ev.open.app/files/hud-usb-aoa.mark");
            if (!mark.isFile()) {
                return false;
            }
            long age = Math.abs(System.currentTimeMillis() - mark.lastModified());
            return age <= 35000L;
        } catch (Throwable unused) {
            return false;
        }
    }

    static boolean projectionDevice(UsbDevice usbDevice) {
        if (usbDevice == null) {
            return false;
        }
        int vendorId = usbDevice.getVendorId();
        int productId = usbDevice.getProductId();
        if (vendorId == APPLE_VENDOR) {
            return true;
        }
        if (vendorId == AOA_VENDOR && productId >= 11520 && productId <= 11525) {
            if (isCasperHudAoaActive()) {
                return false;
            }
            return true;
        }
        return false;
    }

    static boolean usbCarPlay() {
        String prop = prop("sys.usb.config", "");
        if (prop.contains("iap2") || prop.contains("carplay")) {
            return true;
        }
        if (readSmall("/sys/class/android_usb/android0/functions").contains("iap2") && "configured".equals(readSmall("/sys/class/android_usb/android0/state"))) {
            return true;
        }
        try {
            UsbManager usbManager = (UsbManager) ctx.getSystemService("usb");
            if (usbManager == null) {
                return false;
            }
            Iterator<UsbDevice> it = usbManager.getDeviceList().values().iterator();
            while (it.hasNext()) {
                if (projectionDevice(it.next())) {
                    return true;
                }
            }
            return false;
        } catch (Throwable unused) {
            return false;
        }
    }

    static String readSmall(String str) {
        String str2 = "";
        BufferedReader bufferedReader = null;
        try {
            BufferedReader bufferedReader2 = new BufferedReader(new FileReader(str));
            try {
                String readLine = bufferedReader2.readLine();
                if (readLine != null) {
                    str2 = readLine.trim().toLowerCase(Locale.US);
                }
                try {
                    bufferedReader2.close();
                } catch (Throwable unused) {
                }
                return str2;
            } catch (Throwable unused2) {
                bufferedReader = bufferedReader2;
                if (bufferedReader != null) {
                    try {
                        bufferedReader.close();
                    } catch (Throwable unused3) {
                    }
                }
                return "";
            }
        } catch (Throwable unused4) {
            return "";
        }
    }

    static String prop(String str, String str2) {
        try {
            return (String) Class.forName("android.os.SystemProperties").getMethod("get", String.class, String.class).invoke(null, str, str2);
        } catch (Throwable unused) {
            return str2;
        }
    }

    static void note(String str) {
        String str2 = "USB CarPlay first: " + str.trim();
        mod.log(str2);
        try {
            File file = new File(ctx.getFilesDir(), "evl-usb-carplay.log");
            if (file.length() > 65536) {
                file.delete();
            }
            FileWriter fileWriter = new FileWriter(file, true);
            try {
                fileWriter.write(new SimpleDateFormat("MM-dd HH:mm:ss", Locale.US).format(new Date()) + " +" + (SystemClock.elapsedRealtime() / POLL_MS) + "s " + str2 + "\n");
            } finally {
                fileWriter.close();
            }
        } catch (Throwable unused) {
        }
    }

    static File markFile() {
        return new File(ctx.getFilesDir(), MARK);
    }

    static boolean marked() {
        try {
            return markFile().exists();
        } catch (Throwable unused) {
            return false;
        }
    }

    static void mark(boolean z) {
        try {
            File markFile = markFile();
            if (z && !markFile.exists()) {
                new FileOutputStream(markFile).close();
                note(" USB CarPlay device noted, wireless Android Auto waits for it at start-up");
            } else if (!z && markFile.exists() && markFile.delete()) {
                note(" USB CarPlay device not seen this start-up, mark cleared");
            }
        } catch (Throwable th) {
            mod.error("USB CarPlay first: mark", th);
        }
    }
}
