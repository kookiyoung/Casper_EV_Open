package casper.ev.open.vehicle;

import hmgapi.hook.MethodHook;

/* renamed from: casper.ev.open.vehicle.j0, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class C0019j0 extends MethodHook {
    C0019j0() {
    }

    protected void beforeHookedMethod(MethodHook.Param param) {
        try {
            if (C0021k0.g()) {
                return;
            }
            param.setResult((Object) null);
        } catch (Throwable unused) {
        }
    }
}
