package casper.ev.open.vehicle;

import hmgapi.hook.MethodHook;

/* loaded from: classes.dex */
class C extends MethodHook {
    C() {
    }

    protected void afterHookedMethod(MethodHook.Param param) {
        C0022l.e("sys.evl.cp", true);
        C0022l.i();
        C0018j.f(J.f, 115, "com.daudio.app.dipo", "com.daudio.app.dipo.ui.DipoActivity", "CarPlay");
        J.g();
    }
}
