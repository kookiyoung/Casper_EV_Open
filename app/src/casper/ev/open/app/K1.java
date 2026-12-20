package casper.ev.open.app;

/* loaded from: classes.dex */
class K1 implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ VehicleActivity f44a;

    K1(VehicleActivity vehicleActivity) {
        this.f44a = vehicleActivity;
    }

    @Override // java.lang.Runnable
    public void run() {
        if (AbstractC0044l.f140a) {
            AbstractC0044l.i();
        } else {
            AbstractC0044l.h(this.f44a);
        }
        this.f44a.V();
        this.f44a.d = 0L;
        this.f44a.V6.run();
        this.f44a.f84a.postDelayed(new J1(this), 3000L);
    }
}
