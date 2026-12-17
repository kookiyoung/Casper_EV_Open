package casper.ev.open.vehicle;

import android.content.Context;

/* renamed from: casper.ev.open.vehicle.f0, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class RunnableC0011f0 implements Runnable {
    final /* synthetic */ Context a;

    RunnableC0011f0(Context context) {
        this.a = context;
    }

    @Override // java.lang.Runnable
    public void run() {
        try {
            Thread.sleep(5000L);
            if (C0013g0.f()) {
                C0013g0.b(this.a, true, 30);
            }
        } catch (InterruptedException unused) {
        }
    }
}
