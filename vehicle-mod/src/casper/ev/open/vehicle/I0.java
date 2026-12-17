package casper.ev.open.vehicle;

import hmgapi.hook.MethodHook;

/* loaded from: classes.dex */
class I0 extends MethodHook {
    I0() {
    }

    protected void beforeHookedMethod(MethodHook.Param param) {
        try {
            if (J0.b()) {
                J0.f(param.method.getName(), param.args);
            }
        } catch (Throwable unused) {
        }
    }
}
