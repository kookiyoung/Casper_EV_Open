package casper.ev.open.app;

/* renamed from: casper.ev.open.app.c2, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class RunnableC0011c2 implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ VehicleActivity f107a;

    RunnableC0011c2(VehicleActivity vehicleActivity) {
        this.f107a = vehicleActivity;
    }

    @Override // java.lang.Runnable
    public void run() {
        int i;
        if (this.f107a.b) {
            long currentTimeMillis = System.currentTimeMillis();
            if (!this.f107a.Q6) {
                VehicleActivity vehicleActivity = this.f107a;
                long bmsInterval = (vehicleActivity.c || (i = vehicleActivity.k) == 1 || ((i == 6 || i == 8) && AbstractC0044l.f140a)) ? 5000L : 60000L;
                if (currentTimeMillis - vehicleActivity.d > bmsInterval) {
                    VehicleActivity vehicleActivity2 = this.f107a;
                    vehicleActivity2.d = currentTimeMillis;
                    vehicleActivity2.Q6 = true;
                    VehicleActivity.bgWorker().post(new Z1(this));
                }
            }
            if (!this.f107a.R6) {
                VehicleActivity vehicleActivity3 = this.f107a;
                if (vehicleActivity3.k == 0 && currentTimeMillis - vehicleActivity3.Q > 10000) {
                    vehicleActivity3.Q = currentTimeMillis;
                    vehicleActivity3.R6 = true;
                    VehicleActivity.bgWorker().post(new RunnableC0003a2(this));
                }
            }
            if (!this.f107a.W6) {
                this.f107a.W6 = true;
                VehicleActivity.snapWorker().post(new RunnableC0007b2(this));
            } else {
                VehicleActivity vehicleActivity4 = this.f107a;
                vehicleActivity4.f84a.removeCallbacks(vehicleActivity4.V6);
                VehicleActivity vehicleActivity5 = this.f107a;
                vehicleActivity5.f84a.postDelayed(vehicleActivity5.V6, 1000L);
            }
        }
    }
}
