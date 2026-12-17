package casper.ev.open.app;

/* renamed from: casper.ev.open.app.i, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class RunnableC0032i implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ ChargeService f128a;

    RunnableC0032i(ChargeService chargeService) {
        this.f128a = chargeService;
    }

    @Override // java.lang.Runnable
    public void run() {
        boolean z = System.currentTimeMillis() - this.f128a.b > 4000;
        if (!AbstractC0024g.i()) {
            AbstractC0024g.m();
            this.f128a.b();
        } else if (z && AbstractC0024g.h() == 0) {
            this.f128a.b();
        } else {
            this.f128a.f13a.postDelayed(this, 1000L);
        }
    }
}
