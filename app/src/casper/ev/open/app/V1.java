package casper.ev.open.app;

/* loaded from: classes.dex */
class V1 implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ int f83a;
    final /* synthetic */ int b;
    final /* synthetic */ int c;
    final /* synthetic */ int d;
    final /* synthetic */ VehicleActivity e;

    V1(VehicleActivity vehicleActivity, int i, int i2, int i3, int i4) {
        this.e = vehicleActivity;
        this.f83a = i;
        this.b = i2;
        this.c = i3;
        this.d = i4;
    }

    @Override // java.lang.Runnable
    public void run() {
        this.e.f84a.post(new U1(this, VehicleActivity.W(this.f83a, this.b, this.c, this.d)));
    }
}
