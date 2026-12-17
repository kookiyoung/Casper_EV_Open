package casper.ev.open.app;

/* renamed from: casper.ev.open.app.f2, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class RunnableC0023f2 implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ VehicleActivity f119a;

    RunnableC0023f2(VehicleActivity vehicleActivity) {
        this.f119a = vehicleActivity;
    }

    @Override // java.lang.Runnable
    public void run() {
        N0.c(this.f119a.getWindow().getDecorView(), M0.c + "/tab" + this.f119a.k);
        if (this.f119a.getIntent().getBooleanExtra("menu", false) && M0.c.equals("ccnc")) {
            this.f119a.s2();
            this.f119a.f84a.postDelayed(new RunnableC0019e2(this), 800L);
        }
    }
}
