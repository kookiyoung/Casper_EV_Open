package casper.ev.open.vehicle;

import hmgapi.hook.MethodHook;

/* loaded from: classes.dex */
class w0 extends MethodHook {
    w0() {
    }

    protected void afterHookedMethod(MethodHook.Param param) {
        G0.b = param.thisObject;
    }
}
