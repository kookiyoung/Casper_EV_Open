package casper.ev.open.vehicle;

import hmgapi.hook.MethodHook;

/* loaded from: classes.dex */
class K extends MethodHook {
    K() {
    }

    protected void afterHookedMethod(MethodHook.Param param) {
        Q.c = param.thisObject;
    }
}
