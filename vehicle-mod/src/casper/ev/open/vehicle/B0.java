package casper.ev.open.vehicle;

import android.os.SystemClock;

/* loaded from: classes.dex */
class B0 implements Runnable {
    B0() {
    }

    @Override // java.lang.Runnable
    public void run() {
        int b = G0.f.b(SystemClock.uptimeMillis());
        if (b != Integer.MIN_VALUE) {
            G0.f(b);
        }
    }
}
