package casper.ev.open.vehicle;

import hmgapi.hook.MethodHook;

/* loaded from: classes.dex */
class A0 extends MethodHook {
    A0() {
    }

    protected void afterHookedMethod(MethodHook.Param param) {
        Object[] objArr = param.args;
        if (objArr == null) {
            return;
        }
        for (Object obj : objArr) {
            if ((obj instanceof Integer) && ((Integer) obj).intValue() == 3) {
                if (G0.e) {
                    G0.e = false;
                    G0.g();
                } else {
                    C0018j.f(G0.h, 116, "com.google.android.projection.sink", "com.google.android.projection.sink.ui.MainActivity", "Android Auto");
                }
                break;
            }
        }
    }
}
