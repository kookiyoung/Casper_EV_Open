package casper.ev.open.vehicle;

import hmgapi.hook.MethodHook;

/* loaded from: classes.dex */
class v0 extends MethodHook {
    v0() {
    }

    protected void afterHookedMethod(MethodHook.Param param) {
        G0.c = param.thisObject;
    }
}
