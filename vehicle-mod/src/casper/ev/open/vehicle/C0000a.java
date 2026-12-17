package casper.ev.open.vehicle;

import android.app.Activity;
import hmgapi.hook.MethodHook;

/* renamed from: casper.ev.open.vehicle.a, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class C0000a extends MethodHook {
    C0000a() {
    }

    protected void afterHookedMethod(MethodHook.Param param) {
        try {
            C0006d.a((Activity) param.thisObject);
        } catch (Throwable th) {
            C0006d.d("vehicle: AA fill attach " + th);
        }
    }
}
