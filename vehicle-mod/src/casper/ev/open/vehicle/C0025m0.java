package casper.ev.open.vehicle;

import android.content.Intent;
import android.os.Bundle;
import hmgapi.hook.MethodHook;
import java.lang.reflect.Member;

/* renamed from: casper.ev.open.vehicle.m0, reason: case insensitive filesystem */
/* loaded from: classes.dex */
final class C0025m0 {
    static final String a = "com.hkmc.bluetooth";
    static final String b = "android.bluetooth.pbap.dialog.action.LAUNCH";
    static boolean c;

    private C0025m0() {
    }

    static void a(ClassLoader classLoader) throws Exception {
        if (c) {
            return;
        }
        c = true;
        Class.forName("hmgapi.hook.Bridge", false, C0025m0.class.getClassLoader()).getMethod("hookMethod", Member.class, MethodHook.class).invoke(null, Class.forName("android.app.ContextImpl").getDeclaredMethod("startActivity", Intent.class, Bundle.class), new C0023l0());
    }
}
