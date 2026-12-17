package casper.ev.open.vehicle;

import hmgapi.hook.MethodHook;

/* loaded from: classes.dex */
class A0 extends MethodHook {
    A0() {
    }

    protected void afterHookedMethod(MethodHook.Param param) {
        Object[] objArr;
        if (!G0.e || (objArr = param.args) == null) {
            return;
        }
        for (Object obj : objArr) {
            if ((obj instanceof Integer) && ((Integer) obj).intValue() == 3) {
                G0.e = false;
                G0.g();
            }
        }
    }
}
