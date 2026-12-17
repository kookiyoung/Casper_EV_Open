package casper.ev.open.vehicle;

import hmgapi.hook.MethodHook;
import java.lang.reflect.Method;

/* renamed from: casper.ev.open.vehicle.u, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class C0037u extends MethodHook {
    final /* synthetic */ Method a;
    final /* synthetic */ Method b;
    final /* synthetic */ Method c;
    final /* synthetic */ Method d;
    final /* synthetic */ Method e;

    C0037u(Method method, Method method2, Method method3, Method method4, Method method5) {
        this.a = method;
        this.b = method2;
        this.c = method3;
        this.d = method4;
        this.e = method5;
    }

    protected void afterHookedMethod(MethodHook.Param param) {
        if (C0038v.g) {
            return;
        }
        C0038v.g = true;
        Thread thread = new Thread(new RunnableC0036t(this, param), "evl-bt-retry");
        thread.setDaemon(true);
        thread.start();
    }
}
