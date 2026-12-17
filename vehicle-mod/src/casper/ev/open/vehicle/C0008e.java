package casper.ev.open.vehicle;

import hmgapi.hook.MethodHook;

/* renamed from: casper.ev.open.vehicle.e, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class C0008e extends MethodHook {
    C0008e() {
    }

    protected void afterHookedMethod(MethodHook.Param param) {
        C0012g.c = param.thisObject;
    }
}
