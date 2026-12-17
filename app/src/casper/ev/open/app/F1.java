package casper.ev.open.app;

/* loaded from: classes.dex */
class F1 implements D2 {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ VehicleActivity f24a;

    F1(VehicleActivity vehicleActivity) {
        this.f24a = vehicleActivity;
    }

    @Override // casper.ev.open.app.D2
    public void a(int i) {
        VehicleActivity vehicleActivity = this.f24a;
        vehicleActivity.q0(vehicleActivity.s6, i, "com.hkmc.micom.hev", "com.hkmc.hev.IHEVService", 59, new int[]{i});
    }
}
