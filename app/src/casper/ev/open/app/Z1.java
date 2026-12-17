package casper.ev.open.app;

/* loaded from: classes.dex */
class Z1 implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ RunnableC0011c2 f95a;

    Z1(RunnableC0011c2 runnableC0011c2) {
        this.f95a = runnableC0011c2;
    }

    @Override // java.lang.Runnable
    public void run() {
        String v2 = VehicleActivity.v2(2);
        this.f95a.f107a.Q6 = false;
        if (v2 == null) {
            return;
        }
        this.f95a.f107a.y("bms", v2);
        this.f95a.f107a.f84a.post(new Y1(this, v2));
    }
}
