package casper.ev.open.vehicle;

import android.content.ContentResolver;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import hmgapi.hook.MethodHook;
import hmgapi.hook.ModContext;
import java.lang.reflect.Member;
import java.lang.reflect.Method;

/* loaded from: classes.dex */
final class J {
    static final String a = "carplay_ss_osd";
    static volatile Object b;
    static volatile boolean c;
    static volatile boolean d;
    static volatile boolean e;
    static Context f;
    static H0 g;
    static Handler h;

    private J() {
    }

    static void a() {
        d = false;
        try {
            Object obj = b;
            obj.getClass().getMethod("restartBonjour", null).invoke(obj, null);
            d("vehicle: CarPlay announced again (Bonjour)");
        } catch (Throwable th) {
            d("vehicle: CarPlay announce failed " + th);
        }
    }

    static void b() {
        c = false;
        if (d) {
            h.postDelayed(new H(), 1000L);
        }
    }

    static void c(Context context, ClassLoader classLoader) throws Exception {
        h = new Handler(Looper.getMainLooper());
        f = context.getApplicationContext();
        C0022l.a("sys.evl.cp", "com.daudio.app.dipo");
        Class<?> cls = Class.forName("com.daudio.app.dipo.telechips.CarPlayService", false, classLoader);
        Method method = Class.forName("hmgapi.hook.Bridge", false, J.class.getClassLoader()).getMethod("hookMethod", Member.class, MethodHook.class);
        method.invoke(null, cls.getDeclaredMethod("onCreate", null), new B());
        for (Method method2 : cls.getDeclaredMethods()) {
            if (method2.getName().equals("onSessionStarted")) {
                method.invoke(null, method2, new C());
            }
            if (method2.getName().equals("onSessionFinalized")) {
                method.invoke(null, method2, new D());
            }
        }
        ContentResolver contentResolver = context.getContentResolver();
        g = new H0(Settings.System.getInt(contentResolver, a, -1));
        contentResolver.registerContentObserver(Settings.System.getUriFor(a), false, new F(h, contentResolver, new E()));
    }

    static void d(String str) {
        try {
            ModContext modContext = Entry.t;
            if (modContext != null) {
                modContext.log(str);
            }
        } catch (Throwable unused) {
        }
    }

    static void e(int i) {
        Object obj = b;
        if (obj == null || !c || d) {
            d("vehicle: CarPlay full screen " + i + " (no wireless session, next connection)");
            return;
        }
        d = true;
        e = true;
        try {
            obj.getClass().getMethod("disconnectCarPlay", null).invoke(obj, null);
            d("vehicle: CarPlay full screen " + i + ", restarting the wireless session");
            h.postDelayed(new G(), 8000L);
        } catch (Throwable th) {
            d = false;
            d("vehicle: CarPlay restart failed " + th);
        }
    }

    static void f() {
        c = true;
    }

    static void g() {
        if (e) {
            e = false;
            h.postDelayed(new I(), 1500L);
        }
    }
}
