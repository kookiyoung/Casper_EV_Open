package casper.ev.open.app;

/* renamed from: casper.ev.open.app.i2, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class RunnableC0035i2 implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ int f131a;
    final /* synthetic */ VehicleActivity b;

    RunnableC0035i2(VehicleActivity vehicleActivity, int i) {
        this.b = vehicleActivity;
        this.f131a = i;
    }

    @Override // java.lang.Runnable
    public void run() {
        AbstractC0024g.e("com.hkmc.micom.mode", "com.hkmc.mode.IModeManager", 98, this.f131a, 0);
    }
}
