package casper.ev.open.app;

import android.os.SystemClock;

/* loaded from: classes.dex */
class O1 implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ int[] f57a;
    final /* synthetic */ P1 b;

    O1(P1 p1, int[] iArr) {
        this.b = p1;
        this.f57a = iArr;
    }

    @Override // java.lang.Runnable
    public void run() {
        this.b.f61a.f65a.C6 = false;
        long uptimeMillis = SystemClock.uptimeMillis();
        VehicleActivity vehicleActivity = this.b.f61a.f65a;
        if (uptimeMillis < vehicleActivity.E6) {
            return;
        }
        vehicleActivity.r0(this.f57a);
    }
}
