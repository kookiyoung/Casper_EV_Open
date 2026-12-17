package casper.ev.open.vehicle;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import hmgapi.hook.MethodHook;
import java.lang.reflect.Member;
import java.lang.reflect.Method;

/* loaded from: classes.dex */
final class A {
    static final long a = 30000;
    static boolean b;
    static volatile int c;
    static volatile int d;
    static volatile int e;
    static volatile int f;
    static volatile boolean g;
    static Handler h;

    private A() {
    }

    static void a(ClassLoader classLoader) throws Exception {
        if (b) {
            return;
        }
        b = true;
        h = new Handler(Looper.getMainLooper());
        Class<?> cls = Class.forName("com.daudio.app.dipo.telechips.CarPlayService", false, classLoader);
        Method method = Class.forName("hmgapi.hook.Bridge", false, A.class.getClassLoader()).getMethod("hookMethod", Member.class, MethodHook.class);
        int i = 0;
        for (Method method2 : cls.getDeclaredMethods()) {
            String name = method2.getName();
            Class<?>[] parameterTypes = method2.getParameterTypes();
            if (name.equals("onModeChanged")) {
                method.invoke(null, method2, new C0039w());
            } else if (name.equals("onSessionFinalized")) {
                method.invoke(null, method2, new C0040x());
            } else {
                if (name.equals("onSessionStarted") && parameterTypes.length == 1 && parameterTypes[0] == Integer.TYPE) {
                    method.invoke(null, method2, new C0041y());
                }
            }
            i++;
        }
        if (i >= 3) {
            return;
        }
        throw new IllegalStateException("CarPlayService callbacks found: " + i);
    }

    static boolean b() {
        try {
            long parseLong = Long.parseLong(C0022l.b("sys.evl.cpreset"));
            if (parseLong > 0) {
                return SystemClock.elapsedRealtime() - parseLong < a;
            }
            return false;
        } catch (Throwable unused) {
            return false;
        }
    }

    static void c() {
        if (g) {
            g = false;
            int i = f;
            int[] iArr = {1, 2};
            for (int i2 = 0; i2 < 2; i2++) {
                int i3 = iArr[i2];
                h.postDelayed(new RunnableC0042z(i, i3), i3 * 3000);
            }
        }
    }
}
