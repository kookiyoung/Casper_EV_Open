package casper.ev.open.app;

/* renamed from: casper.ev.open.app.t1, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class RunnableC0076t1 implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ RunnableC0079u1 f173a;

    RunnableC0076t1(RunnableC0079u1 runnableC0079u1) {
        this.f173a = runnableC0079u1;
    }

    @Override // java.lang.Runnable
    public void run() {
        this.f173a.f177a.S5 = System.currentTimeMillis();
        if (AbstractC0024g.l()) {
            return;
        }
        this.f173a.f177a.runOnUiThread(new RunnableC0073s1(this));
    }
}
