package casper.ev.open.app;

/* renamed from: casper.ev.open.app.j0, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class RunnableC0037j0 implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ String f133a;
    final /* synthetic */ RunnableC0041k0 b;

    RunnableC0037j0(RunnableC0041k0 runnableC0041k0, String str) {
        this.b = runnableC0041k0;
        this.f133a = str;
    }

    @Override // java.lang.Runnable
    public void run() {
        this.b.e.f74a.post(new RunnableC0033i0(this, StatusActivity.l0(this.f133a)));
    }
}
