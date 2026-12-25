package casper.ev.open.vehicle;

import android.bluetooth.BluetoothAdapter;
import android.content.BroadcastReceiver;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Parcel;
import android.os.SystemClock;
import android.provider.Settings;
import hmgapi.hook.MethodHook;
import hmgapi.hook.ModContext;
import java.lang.reflect.Constructor;
import java.lang.reflect.Member;
import java.lang.reflect.Method;

/* loaded from: classes.dex */
final class G0 {
    static final String a = "com.google.android.projection.sink";
    static volatile Object b;
    static volatile Object c;
    static volatile String d;
    static volatile boolean e;
    static H0 f;
    static Handler g;
    static Context h;
    static ClassLoader i;

    private G0() {
    }

    static Object a(Object obj, String str) throws Exception {
        for (Class<?> cls = obj.getClass(); cls != null; cls = cls.getSuperclass()) {
            for (Method method : cls.getDeclaredMethods()) {
                if (method.getName().equals(str) && method.getParameterTypes().length == 0) {
                    method.setAccessible(true);
                    return method.invoke(obj, null);
                }
            }
        }
        throw new NoSuchMethodException(str);
    }

    static void b() {
        String str = d;
        if (str == null) {
            return;
        }
        d = null;
        g.postDelayed(new F0(str), 1000L);
    }

    static void c() {
        try {
            Object obj = b;
            if (obj != null) {
                for (Method method : obj.getClass().getDeclaredMethods()) {
                    if (method.getName().equals("requestByeByeMsg") && method.getParameterTypes().length == 2) {
                        method.setAccessible(true);
                        method.invoke(obj, 1, 0L);
                        ModContext modContext = Entry.t;
                        if (modContext != null) {
                            modContext.log("vehicle: Android Auto connected by itself while CarPlay ran: Android Auto ended, CarPlay stays");
                            return;
                        }
                        return;
                    }
                }
            }
            ModContext modContext2 = Entry.t;
            if (modContext2 != null) {
                modContext2.log("vehicle: Android Auto over CarPlay - requestByeByeMsg not found, both left up");
            }
        } catch (Throwable th) {
            ModContext modContext3 = Entry.t;
            if (modContext3 != null) {
                modContext3.error("vehicle: AA over CarPlay end", th);
            }
        }
    }

    static void d(Context context, ClassLoader classLoader) throws Exception {
        i = classLoader;
        h = context;
        C0022l.a("sys.evl.aa", a);
        g = new Handler(Looper.getMainLooper());
        Method method = Class.forName("hmgapi.hook.Bridge", false, G0.class.getClassLoader()).getMethod("hookMethod", Member.class, MethodHook.class);
        for (Constructor<?> constructor : Class.forName("com.google.android.projection.service.GalConnectionManager", false, classLoader).getDeclaredConstructors()) {
            method.invoke(null, constructor, new v0());
        }
        for (Method method2 : Class.forName("com.google.android.projection.service.GalReceiverService", false, classLoader).getDeclaredMethods()) {
            if (method2.getName().equals("onCreate") && method2.getParameterTypes().length == 0) {
                method.invoke(null, method2, new w0());
            }
            if (method2.getName().equals("onDisconnected")) {
                method.invoke(null, method2, new x0());
            }
            if (method2.getName().equals("onConnected")) {
                method.invoke(null, method2, new z0());
            }
            if (method2.getName().equals("requestWLDeviceConnectStatusUpdate")) {
                method.invoke(null, method2, new A0());
            }
        }
        ContentResolver contentResolver = context.getContentResolver();
        f = new H0(Settings.System.getInt(contentResolver, "androidauto_ss_osd", -1));
        contentResolver.registerContentObserver(Settings.System.getUriFor("androidauto_ss_osd"), false, new C0(g, contentResolver, new B0()));
        try {
            context.registerReceiver(new BroadcastReceiver() {
                @Override
                public void onReceive(Context c, Intent intent) {
                    try {
                        java.io.File flag = new java.io.File("/data/data/casper.ev.open.app/files/hud-mode.flag");
                        if (flag.canRead()) {
                            java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader(flag));
                            try {
                                String line = br.readLine();
                                if (line != null && line.trim().startsWith("0")) {
                                    if (Entry.t != null) {
                                        Entry.t.log("vehicle: HUD AA reconnect skipped (HUD mode OFF)");
                                    }
                                    return;
                                }
                            } finally {
                                br.close();
                            }
                        }
                        if ("1".equals(C0022l.b("sys.evl.aa"))) {
                            if (Entry.t != null) {
                                Entry.t.log("vehicle: HUD AA reconnect skipped (already connected)");
                            }
                            return;
                        }
                        String btAddr = intent != null ? intent.getStringExtra("bt_addr") : null;
                        if (btAddr == null || btAddr.length() < 17) {
                            btAddr = C0022l.b("persist.sys.evl.aaaddr");
                        }
                        if (btAddr != null && btAddr.length() >= 17) {
                            if (Entry.t != null) {
                                Entry.t.log("vehicle: HUD requested wireless AA reconnect to " + btAddr);
                            }
                            g.post(new F0(btAddr));
                        } else if (Entry.t != null) {
                            Entry.t.log("vehicle: HUD AA reconnect skipped (no saved BT MAC)");
                        }
                    } catch (Throwable th) {
                        if (Entry.t != null) {
                            Entry.t.error("vehicle: HUD AA reconnect", th);
                        }
                    }
                }
            }, new IntentFilter("casper.ev.open.app.HUD_RECONNECT_WIRELESS_AA"));
        } catch (Throwable th) {
            if (Entry.t != null) {
                Entry.t.error("vehicle: register HUD AA reconnect receiver", th);
            }
        }
    }

    static void e() {
        try {
            Object obj = c;
            if (obj != null && ((Number) a(obj, "getGpmConnectMode")).intValue() == 2) {
                for (Method method : obj.getClass().getDeclaredMethods()) {
                    if (method.getName().equals("getSessionBtAddress") && method.getParameterTypes().length == 1) {
                        method.setAccessible(true);
                        String str = (String) method.invoke(obj, -1);
                        if (str != null && str.length() >= 17) {
                            C0022l.f("persist.sys.evl.aaaddr", str);
                            C0028o.c(h, BluetoothAdapter.getDefaultAdapter().getRemoteDevice(str).getName());
                            return;
                        }
                        return;
                    }
                }
            }
        } catch (Throwable th) {
            ModContext modContext = Entry.t;
            if (modContext != null) {
                modContext.error("vehicle: AA phone name", th);
            }
        }
    }

    static void f(int i2) {
        String str;
        Object obj = b;
        Object obj2 = c;
        if (obj == null || obj2 == null) {
            return;
        }
        try {
            if (((Number) a(obj2, "getGpmConnectMode")).intValue() == 2) {
                str = null;
                for (Method method : obj2.getClass().getDeclaredMethods()) {
                    if (method.getName().equals("getSessionBtAddress") && method.getParameterTypes().length == 1) {
                        method.setAccessible(true);
                        str = (String) method.invoke(obj2, -1);
                    }
                }
            } else {
                str = null;
            }
            if (str != null && str.length() >= 17) {
                d = str;
                for (Method method2 : obj.getClass().getDeclaredMethods()) {
                    if (method2.getName().equals("requestByeByeMsg") && method2.getParameterTypes().length == 2) {
                        method2.setAccessible(true);
                        method2.invoke(obj, 1, 0L);
                        ModContext modContext = Entry.t;
                        StringBuilder sb = new StringBuilder();
                        sb.append("vehicle: AA split screen ");
                        sb.append(i2 == 1 ? "on" : "off");
                        sb.append(" -> ending the session to reconnect");
                        modContext.log(sb.toString());
                        g.postDelayed(new D0(), 10000L);
                        return;
                    }
                }
                d = null;
                Entry.t.log("vehicle: AA reconnect - requestByeByeMsg not found");
                return;
            }
            ModContext modContext2 = Entry.t;
            StringBuilder sb2 = new StringBuilder();
            sb2.append("vehicle: AA split screen ");
            sb2.append(i2 == 1 ? "on" : "off");
            sb2.append(" - no wireless session, applies on the next connection");
            modContext2.log(sb2.toString());
        } catch (Throwable th) {
            d = null;
            Entry.t.error("vehicle: AA reconnect", th);
        }
    }

    static void g() {
        if (C0018j.e()) {
            if (Entry.t != null) {
                Entry.t.log("vehicle: AA reconnected, reverse camera active - screen kept");
            }
            return;
        }
        Parcel obtain = Parcel.obtain();
        Parcel obtain2 = Parcel.obtain();
        try {
            IBinder iBinder = (IBinder) Class.forName("android.os.ServiceManager").getMethod("getService", String.class).invoke(null, "com.hkmc.micom.mode");
            obtain.writeInt(116);
            obtain.writeInt(0);
            obtain.writeString("casper.ev.open.app");
            obtain.writeString("casper.ev.open.app.focus");
            iBinder.transact(1, obtain, obtain2, 0);
            Intent intent = new Intent();
            intent.setClassName(a, "com.google.android.projection.sink.ui.MainActivity");
            intent.addFlags(268435456);
            h.startActivity(intent);
            Entry.t.log("vehicle: AA reconnected with the new setting, AA screen shown");
        } catch (Throwable th) {
            Entry.t.error("vehicle: AA screen", th);
        } finally {
            obtain.recycle();
            obtain2.recycle();
        }
    }

    static boolean h() {
        try {
            Object obj = c;
            if (obj == null) {
                return false;
            }
            if (((Number) a(obj, "getGpmConnectMode")).intValue() != 2) {
                return false;
            }
            return SystemClock.elapsedRealtime() >= Long.parseLong(C0022l.b("sys.evl.cphold"));
        } catch (Throwable unused) {
            return false;
        }
    }
}
