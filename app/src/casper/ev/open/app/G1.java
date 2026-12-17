package casper.ev.open.app;

/* loaded from: classes.dex */
class G1 implements D2 {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ VehicleActivity f28a;

    G1(VehicleActivity vehicleActivity) {
        this.f28a = vehicleActivity;
    }

    @Override // casper.ev.open.app.D2
    public void a(int i) {
        VehicleActivity vehicleActivity = this.f28a;
        vehicleActivity.q0(vehicleActivity.t6, i, "com.hkmc.micom.usm", "com.hkmc.usm.IUSMService", 175, new int[]{VehicleActivity.y7[i]});
    }
}
