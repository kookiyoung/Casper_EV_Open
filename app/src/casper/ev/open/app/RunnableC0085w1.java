package casper.ev.open.app;

/* renamed from: casper.ev.open.app.w1, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class RunnableC0085w1 implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ VehicleActivity f185a;

    RunnableC0085w1(VehicleActivity vehicleActivity) {
        this.f185a = vehicleActivity;
    }

    @Override // java.lang.Runnable
    public void run() {
        if (AbstractC0024g.h() == 0) {
            this.f185a.runOnUiThread(new RunnableC0082v1(this));
        }
    }
}
