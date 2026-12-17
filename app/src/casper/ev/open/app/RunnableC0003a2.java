package casper.ev.open.app;

/* renamed from: casper.ev.open.app.a2, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class RunnableC0003a2 implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ RunnableC0011c2 f99a;

    RunnableC0003a2(RunnableC0011c2 runnableC0011c2) {
        this.f99a = runnableC0011c2;
    }

    @Override // java.lang.Runnable
    public void run() {
        String v2 = VehicleActivity.v2(3);
        if (v2 != null) {
            VehicleActivity vehicleActivity = this.f99a.f107a;
            vehicleActivity.R = v2;
            vehicleActivity.y("media", v2);
        }
        this.f99a.f107a.R6 = false;
    }
}
