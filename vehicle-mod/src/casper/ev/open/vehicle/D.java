package casper.ev.open.vehicle;

import hmgapi.hook.MethodHook;

/* loaded from: classes.dex */
class D extends MethodHook {
    D() {
    }

    protected void afterHookedMethod(MethodHook.Param param) {
        C0022l.e("sys.evl.cp", false);
        J.b();
    }
}
