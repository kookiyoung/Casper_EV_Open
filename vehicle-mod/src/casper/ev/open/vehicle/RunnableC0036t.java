package casper.ev.open.vehicle;

import hmgapi.hook.MethodHook;

/* renamed from: casper.ev.open.vehicle.t, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class RunnableC0036t implements Runnable {
    final /* synthetic */ MethodHook.Param a;
    final /* synthetic */ C0037u b;

    RunnableC0036t(C0037u c0037u, MethodHook.Param param) {
        this.b = c0037u;
        this.a = param;
    }

    @Override // java.lang.Runnable
    public void run() {
        Object obj = this.a.thisObject;
        C0037u c0037u = this.b;
        C0038v.f(obj, c0037u.a, c0037u.b, c0037u.c, c0037u.d, c0037u.e);
    }
}
