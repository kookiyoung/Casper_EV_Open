package casper.ev.open.app;

/* renamed from: casper.ev.open.app.e2, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class RunnableC0019e2 implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ RunnableC0023f2 f115a;

    RunnableC0019e2(RunnableC0023f2 runnableC0023f2) {
        this.f115a = runnableC0023f2;
    }

    @Override // java.lang.Runnable
    public void run() {
        N0.c(this.f115a.f119a.getWindow().getDecorView(), M0.c + "/menu");
    }
}
