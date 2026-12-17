package casper.ev.open.app;

/* loaded from: classes.dex */
class S1 implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ T1 f72a;

    S1(T1 t1) {
        this.f72a = t1;
    }

    @Override // java.lang.Runnable
    public void run() {
        VehicleActivity vehicleActivity = this.f72a.d;
        vehicleActivity.f84a.removeCallbacks(vehicleActivity.V6);
        VehicleActivity vehicleActivity2 = this.f72a.d;
        vehicleActivity2.f84a.postDelayed(vehicleActivity2.V6, 400L);
    }
}
