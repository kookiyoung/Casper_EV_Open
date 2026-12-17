package casper.ev.open.vehicle;

import hmgapi.hook.MethodHook;
import java.lang.reflect.Member;

/* loaded from: classes.dex */
final class N0 {
    private N0() {
    }

    static void a() throws Exception {
        Class<?> cls = Class.forName("android.os.SystemProperties");
        Class.forName("hmgapi.hook.Bridge", false, N0.class.getClassLoader()).getMethod("hookMethod", Member.class, MethodHook.class).invoke(null, cls.getMethod("set", String.class, String.class), new M0(cls.getMethod("get", String.class)));
    }
}
