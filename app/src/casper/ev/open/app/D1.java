package casper.ev.open.app;

/* loaded from: classes.dex */
class D1 implements D2 {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ VehicleActivity f16a;

    D1(VehicleActivity vehicleActivity) {
        this.f16a = vehicleActivity;
    }

    @Override // casper.ev.open.app.D2
    public void a(int i) {
        VehicleActivity vehicleActivity = this.f16a;
        vehicleActivity.q0(vehicleActivity.q6, i, "com.hkmc.micom.hev", "com.hkmc.hev.IHEVService", 42, new int[]{255, ((i * 10) + 50) * 2, 255, 255});
    }
}
