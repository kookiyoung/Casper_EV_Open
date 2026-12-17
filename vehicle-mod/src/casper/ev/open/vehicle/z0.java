package casper.ev.open.vehicle;

import android.content.Intent;
import hmgapi.hook.MethodHook;
import hmgapi.hook.ModContext;

/* loaded from: classes.dex */
class z0 extends MethodHook {
    z0() {
    }

    protected void afterHookedMethod(MethodHook.Param param) {
        if ("1".equals(C0022l.b("sys.evl.cp"))) {
            if (G0.h()) {
                G0.g.post(new y0(this));
                return;
            }
            try {
                G0.h.sendBroadcast(new Intent("cs.evlink.cpwl.CP_SWITCH").putExtra("to", "Android Auto"));
                ModContext modContext = Entry.t;
                if (modContext != null) {
                    modContext.log("vehicle: Android Auto connected while CarPlay ran: CarPlay asked to end");
                }
            } catch (Throwable th) {
                ModContext modContext2 = Entry.t;
                if (modContext2 != null) {
                    modContext2.error("vehicle: AA over CarPlay", th);
                }
            }
        }
        C0022l.e("sys.evl.aa", true);
        C0022l.f("persist.sys.evl.lastpp", "aa");
        C0022l.i();
        C0018j.f(G0.h, 116, "com.google.android.projection.sink", "com.google.android.projection.sink.ui.MainActivity", "Android Auto");
        G0.e();
    }
}
