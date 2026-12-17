package casper.ev.open.app;

/* loaded from: classes.dex */
class Q1 implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ VehicleActivity f65a;

    Q1(VehicleActivity vehicleActivity) {
        this.f65a = vehicleActivity;
    }

    @Override // java.lang.Runnable
    public void run() {
        if (this.f65a.b) {
            VehicleActivity vehicleActivity = this.f65a;
            if (vehicleActivity.k != 8 || vehicleActivity.C6) {
                return;
            }
            this.f65a.C6 = true;
            this.f65a.D6 = System.currentTimeMillis();
            new Thread(new P1(this), "evl-ev-read").start();
        }
    }
}
