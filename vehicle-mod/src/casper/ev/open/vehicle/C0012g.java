package casper.ev.open.vehicle;

import android.content.Context;
import android.content.IntentFilter;
import hmgapi.hook.MethodHook;
import java.lang.reflect.Constructor;
import java.lang.reflect.Member;
import java.lang.reflect.Method;

/* renamed from: casper.ev.open.vehicle.g, reason: case insensitive filesystem */
/* loaded from: classes.dex */
final class C0012g {
    static final String a = "com.google.android.projection.sink";
    static final String b = "casper.ev.open.vehicle.AA_KEY";
    static volatile Object c;
    static boolean d;

    private C0012g() {
    }

    static boolean a(int i) {
        return i == 85 || i == 126 || i == 127 || i == 87 || i == 88;
    }

    static void b(Context context, ClassLoader classLoader) throws Exception {
        if (d) {
            return;
        }
        d = true;
        Class<?> cls = Class.forName("com.google.android.projection.protocol.InputSource", false, classLoader);
        Method method = Class.forName("hmgapi.hook.Bridge", false, C0012g.class.getClassLoader()).getMethod("hookMethod", Member.class, MethodHook.class);
        for (Constructor<?> constructor : cls.getDeclaredConstructors()) {
            method.invoke(null, constructor, new C0008e());
        }
        Class<?> cls2 = Integer.TYPE;
        context.registerReceiver(new C0010f(cls.getMethod("sendKeyEvent", cls2, cls2, cls2)), new IntentFilter(b));
    }
}
