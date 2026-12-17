package casper.ev.open.vehicle;

import android.content.Intent;
import hmgapi.hook.MethodHook;

/* loaded from: classes.dex */
class x0 extends MethodHook {
    x0() {
    }

    protected void afterHookedMethod(MethodHook.Param param) {
        C0022l.e("sys.evl.aa", false);
        G0.b();
        try {
            G0.h.sendBroadcast(new Intent("cs.evlink.cpwl.AA_ENDED"));
        } catch (Throwable unused) {
        }
    }
}
