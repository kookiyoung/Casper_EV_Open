package casper.ev.open.app;

/* loaded from: classes.dex */
class H1 implements D2 {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ VehicleActivity f32a;

    H1(VehicleActivity vehicleActivity) {
        this.f32a = vehicleActivity;
    }

    @Override // casper.ev.open.app.D2
    public void a(int i) {
        VehicleActivity vehicleActivity = this.f32a;
        vehicleActivity.q0(vehicleActivity.u6, i, "com.hkmc.micom.usm", "com.hkmc.usm.IUSMService", 180, new int[]{VehicleActivity.z7[i]});
    }
}
