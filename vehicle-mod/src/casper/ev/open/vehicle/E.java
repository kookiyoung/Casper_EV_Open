package casper.ev.open.vehicle;

import android.os.SystemClock;

/* loaded from: classes.dex */
class E implements Runnable {
    E() {
    }

    @Override // java.lang.Runnable
    public void run() {
        int b = J.g.b(SystemClock.uptimeMillis());
        if (b != Integer.MIN_VALUE) {
            J.e(b);
        }
    }
}
