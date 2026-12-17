package casper.ev.open.app;

/* renamed from: casper.ev.open.app.u1, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class RunnableC0079u1 implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ VehicleActivity f177a;

    RunnableC0079u1(VehicleActivity vehicleActivity) {
        this.f177a = vehicleActivity;
    }

    @Override // java.lang.Runnable
    public void run() {
        new Thread(new RunnableC0076t1(this), "evl-dark").start();
    }
}
