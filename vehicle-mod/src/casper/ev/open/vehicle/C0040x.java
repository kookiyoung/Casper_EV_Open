package casper.ev.open.vehicle;

import hmgapi.hook.MethodHook;

/* renamed from: casper.ev.open.vehicle.x, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class C0040x extends MethodHook {
    C0040x() {
    }

    protected void beforeHookedMethod(MethodHook.Param param) {
        A.g = A.b() && A.c == 1;
        if (A.b()) {
            StringBuilder sb = new StringBuilder();
            sb.append("vehicle: CarPlay session reconnect by the wireless mod, music ");
            sb.append(A.g ? "on the iPhone, will be put back" : "not on the iPhone");
            Q.c(sb.toString());
        }
        A.f++;
        A.c = 0;
        A.d = 0;
        A.e = 0;
    }
}
