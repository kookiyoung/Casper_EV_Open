package casper.ev.open.vehicle;

import hmgapi.hook.MethodHook;

/* loaded from: classes.dex */
class B extends MethodHook {
    B() {
    }

    protected void afterHookedMethod(MethodHook.Param param) {
        J.b = param.thisObject;
    }
}
