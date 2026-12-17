package casper.ev.open.vehicle;

import android.os.Handler;
import android.os.Looper;
import java.lang.reflect.Method;

/* loaded from: classes.dex */
class s0 implements Runnable {
    final /* synthetic */ String a;
    final /* synthetic */ Method b;
    final /* synthetic */ Object c;
    final /* synthetic */ Object[] d;

    s0(String str, Method method, Object obj, Object[] objArr) {
        this.a = str;
        this.b = method;
        this.c = obj;
        this.d = objArr;
    }

    @Override // java.lang.Runnable
    public void run() {
        try {
            long currentTimeMillis = System.currentTimeMillis() + 30000;
            while (System.currentTimeMillis() < currentTimeMillis && !"1".equals(C0022l.b("sys.evl.cp"))) {
                Thread.sleep(300L);
            }
            if ("1".equals(C0022l.b("sys.evl.cp"))) {
                t0.d("vehicle: start-up: CarPlay came first, Android Auto for " + this.a + " not started");
                return;
            }
            t0.d("vehicle: start-up: no CarPlay in 30 s, Android Auto for " + this.a + " goes on");
            new Handler(Looper.getMainLooper()).post(new RunnableC0034r0(this));
        } catch (Throwable th) {
            t0.d("vehicle: start-up hold " + th);
        }
    }
}
