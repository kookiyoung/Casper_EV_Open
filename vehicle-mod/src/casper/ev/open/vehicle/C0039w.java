package casper.ev.open.vehicle;

import hmgapi.hook.MethodHook;

/* renamed from: casper.ev.open.vehicle.w, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class C0039w extends MethodHook {
    C0039w() {
    }

    protected void beforeHookedMethod(MethodHook.Param param) {
        Object[] objArr = param.args;
        if (objArr == null || objArr.length < 5) {
            return;
        }
        for (int i = 0; i < 5; i++) {
            if (!(objArr[i] instanceof Integer)) {
                return;
            }
        }
        A.c = ((Integer) objArr[1]).intValue();
        A.d = ((Integer) objArr[2]).intValue();
        A.e = ((Integer) objArr[4]).intValue();
    }
}
