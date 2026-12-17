package casper.ev.open.app;

/* loaded from: classes.dex */
class E1 implements D2 {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ VehicleActivity f20a;

    E1(VehicleActivity vehicleActivity) {
        this.f20a = vehicleActivity;
    }

    @Override // casper.ev.open.app.D2
    public void a(int i) {
        VehicleActivity vehicleActivity = this.f20a;
        vehicleActivity.q0(vehicleActivity.r6, i, "com.hkmc.micom.hev", "com.hkmc.hev.IHEVService", 42, new int[]{((i * 10) + 50) * 2, 255, 255, 255});
    }
}
