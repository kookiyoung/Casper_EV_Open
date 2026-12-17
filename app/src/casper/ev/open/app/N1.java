package casper.ev.open.app;

/* loaded from: classes.dex */
class N1 implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ String f53a;
    final /* synthetic */ String b;
    final /* synthetic */ int c;
    final /* synthetic */ int[] d;
    final /* synthetic */ VehicleActivity e;

    N1(VehicleActivity vehicleActivity, String str, String str2, int i, int[] iArr) {
        this.e = vehicleActivity;
        this.f53a = str;
        this.b = str2;
        this.c = i;
        this.d = iArr;
    }

    @Override // java.lang.Runnable
    public void run() {
        this.e.f84a.post(new M1(this, VehicleActivity.A7 ? 0 : AbstractC0024g.e(this.f53a, this.b, this.c, this.d)));
    }
}
