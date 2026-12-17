package casper.ev.open.vehicle;

import hmgapi.hook.MethodHook;

/* loaded from: classes.dex */
class M extends MethodHook {
    final /* synthetic */ int a;
    final /* synthetic */ Class b;

    M(int i, Class cls) {
        this.a = i;
        this.b = cls;
    }

    protected void afterHookedMethod(MethodHook.Param param) {
        try {
            Object[] objArr = param.args;
            if (objArr != null && objArr.length >= 1 && ((Integer) objArr[0]).intValue() == this.a) {
                Q.d = param.thisObject;
                Q.e = this.b;
                J.f();
                if (C0021k0.a()) {
                    new Thread(new L(this), "evl-cp-nowplaying").start();
                }
            }
        } catch (Throwable unused) {
        }
    }
}
