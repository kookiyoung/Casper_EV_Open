package casper.ev.open.vehicle;

import android.os.Handler;
import android.os.Looper;

/* renamed from: casper.ev.open.vehicle.p0, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class RunnableC0031p0 implements Runnable {
    final /* synthetic */ Object a;
    final /* synthetic */ Object[] b;
    final /* synthetic */ String c;
    final /* synthetic */ C0033q0 d;

    RunnableC0031p0(C0033q0 c0033q0, Object obj, Object[] objArr, String str) {
        this.d = c0033q0;
        this.a = obj;
        this.b = objArr;
        this.c = str;
    }

    @Override // java.lang.Runnable
    public void run() {
        try {
            long currentTimeMillis = System.currentTimeMillis() + 15000;
            while (System.currentTimeMillis() < currentTimeMillis && "1".equals(C0022l.b("sys.evl.cp"))) {
                Thread.sleep(300L);
            }
            Thread.sleep(1500L);
            Object[] objArr = new Object[1];
            Object obj = new Object();
            boolean[] zArr = new boolean[1];
            new Handler(Looper.getMainLooper()).post(new RunnableC0029o0(this, objArr, obj, zArr));
            synchronized (obj) {
                try {
                    if (!zArr[0]) {
                        obj.wait(5000L);
                    }
                } finally {
                }
            }
            if (objArr[0] != null) {
                t0.d("vehicle: phone switch replay " + objArr[0]);
            }
            StringBuilder sb = new StringBuilder();
            sb.append("vehicle: phone switch: CarPlay ");
            sb.append("1".equals(C0022l.b("sys.evl.cp")) ? "still up" : "ended");
            sb.append(", connect asked again for ");
            sb.append(this.c);
            t0.d(sb.toString());
        } catch (Throwable th) {
            try {
                t0.d("vehicle: phone switch failed " + th);
            } finally {
                t0.d = false;
            }
        }
    }
}
