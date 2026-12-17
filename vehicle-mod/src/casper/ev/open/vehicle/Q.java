package casper.ev.open.vehicle;

import android.content.Context;
import android.content.IntentFilter;
import hmgapi.hook.MethodHook;
import hmgapi.hook.ModContext;
import java.lang.reflect.Field;
import java.lang.reflect.Member;
import java.lang.reflect.Method;

/* loaded from: classes.dex */
final class Q {
    static final String a = "com.daudio.app.dipo";
    static final String b = "casper.ev.open.vehicle.CARPLAY_KEY";
    static volatile Object c;
    static volatile Object d;
    static volatile Class<?> e;
    static ClassLoader f;
    static boolean g;
    static volatile boolean h;

    private Q() {
    }

    static boolean a() {
        try {
            Object obj = d;
            Class<?> cls = e;
            if (obj != null && cls != null) {
                Field declaredField = cls.getDeclaredField("ac");
                declaredField.setAccessible(true);
                Object obj2 = declaredField.get(obj);
                if (obj2 == null) {
                    return false;
                }
                return Boolean.TRUE.equals(obj2.getClass().getMethod("Iap2SvcNowPlayingStart", null).invoke(obj2, null));
            }
            return false;
        } catch (Throwable unused) {
            return false;
        }
    }

    static void b(Context context, ClassLoader classLoader) throws Exception {
        if (g) {
            return;
        }
        g = true;
        f = classLoader;
        Class<?> cls = Class.forName("com.daudio.app.dipo.service.DipoService", false, classLoader);
        Method method = Class.forName("hmgapi.hook.Bridge", false, Q.class.getClassLoader()).getMethod("hookMethod", Member.class, MethodHook.class);
        method.invoke(null, cls.getDeclaredMethod("onCreate", null), new K());
        try {
            Class<?> cls2 = Class.forName("com.daudio.app.dipo.e.b", false, classLoader);
            Class<?> cls3 = Class.forName("com.daudio.app.dipo.telechips.CarPlayTransportType", false, classLoader);
            method.invoke(null, cls2.getDeclaredMethod("e", Integer.TYPE), new M(((Integer) cls3.getMethod("getValue", null).invoke(cls3.getField("Wireless").get(null), null)).intValue(), cls2));
        } catch (Throwable th) {
            c("vehicle: CarPlay now playing hook missing " + th);
        }
        context.getApplicationContext().registerReceiver(new P(), new IntentFilter(b));
    }

    static void c(String str) {
        try {
            ModContext modContext = Entry.t;
            if (modContext != null) {
                modContext.log(str);
            }
        } catch (Throwable unused) {
        }
    }

    static void d() {
        int[] iArr = {0, 5000, 10000, 25000};
        int i = 0;
        for (int i2 = 0; i2 < 4; i2++) {
            try {
                Thread.sleep(iArr[i2]);
                if (a()) {
                    i++;
                }
            } catch (InterruptedException unused) {
                return;
            }
        }
        c("vehicle: CarPlay now playing updates asked (wireless, " + i + "/4 accepted)");
    }

    static void e() {
        if (h) {
            return;
        }
        h = true;
        try {
            d();
        } finally {
            h = false;
        }
    }

    static void f(String str) throws Exception {
        boolean z = true;
        if (str == null || c == null) {
            c("vehicle: CarPlay key " + str + " (no CarPlay service yet)");
            return;
        }
        Class<?> cls = Class.forName("com.daudio.app.dipo.telechips.CarPlayConsumer", false, f);
        @SuppressWarnings({"unchecked", "rawtypes"})
        Enum valueOf = Enum.valueOf((Class) cls, str);
        Class<?> cls2 = c.getClass();
        while (cls2 != null && cls2 != Object.class) {
            Field[] declaredFields = cls2.getDeclaredFields();
            int length = declaredFields.length;
            int i = 0;
            while (i < length) {
                Field field = declaredFields[i];
                if (!field.getType().isPrimitive()) {
                    field.setAccessible(z);
                    Object obj = field.get(c);
                    if (obj != null) {
                        for (Method method : obj.getClass().getMethods()) {
                            Class<?>[] parameterTypes = method.getParameterTypes();
                            if (parameterTypes.length == 2 && parameterTypes[0] == cls && parameterTypes[1] == Boolean.TYPE && method.getReturnType() == Void.TYPE) {
                                method.invoke(obj, valueOf, Boolean.TRUE);
                                method.invoke(obj, valueOf, Boolean.FALSE);
                                c("vehicle: CarPlay key " + str);
                                return;
                            }
                        }
                    }
                }
                i++;
                z = true;
            }
            cls2 = cls2.getSuperclass();
            z = true;
        }
        c("vehicle: CarPlay key " + str + " (no controller found)");
    }
}
