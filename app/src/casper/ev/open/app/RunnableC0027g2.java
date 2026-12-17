package casper.ev.open.app;

/* renamed from: casper.ev.open.app.g2, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class RunnableC0027g2 implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ int f123a;
    final /* synthetic */ int b;
    final /* synthetic */ String c;
    final /* synthetic */ VehicleActivity d;

    RunnableC0027g2(VehicleActivity vehicleActivity, int i, int i2, String str) {
        this.d = vehicleActivity;
        this.f123a = i;
        this.b = i2;
        this.c = str;
    }

    @Override // java.lang.Runnable
    public void run() {
        if (this.d.b) {
            java.util.Map map = this.c != null ? VehicleActivity.c1(this.c) : null;
            this.d.cacheSnapshot(this.f123a, this.b, map);
            this.d.V1(this.f123a, this.b, this.c);
            int curPage = this.d.k;
            if (curPage == 2 && map != null) {
                this.d.T1(map);
            }
            if (curPage == 0 || curPage == 7) {
                this.d.X1(this.f123a, map);
            }
            if (curPage == 0) {
                this.d.P0();
            }
            this.d.W1();
            this.d.g();
            VehicleActivity vehicleActivity2 = this.d;
            if (!vehicleActivity2.T6) {
                vehicleActivity2.T6 = true;
                VehicleActivity.r2("first data", vehicleActivity2.B2);
            }
            VehicleActivity vehicleActivity3 = this.d;
            vehicleActivity3.f84a.removeCallbacks(vehicleActivity3.V6);
            VehicleActivity vehicleActivity4 = this.d;
            long nextDelay = (curPage == 2) ? 150L : (curPage == 0 || curPage == 1) ? 2500L : 3000L;
            vehicleActivity4.f84a.postDelayed(vehicleActivity4.V6, nextDelay);
        }
    }
}
