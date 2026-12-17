package casper.ev.open.app;

/* loaded from: classes.dex */
class L1 implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ VehicleActivity f47a;

    L1(VehicleActivity vehicleActivity) {
        this.f47a = vehicleActivity;
    }

    @Override // java.lang.Runnable
    public void run() {
        VehicleActivity vehicleActivity = this.f47a;
        O2 o2 = vehicleActivity.w6;
        if (o2.b) {
            vehicleActivity.s0(o2, 70);
        }
    }
}
