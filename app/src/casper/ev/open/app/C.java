package casper.ev.open.app;

/* loaded from: classes.dex */
class C implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ StatusActivity f9a;

    C(StatusActivity statusActivity) {
        this.f9a = statusActivity;
    }

    @Override // java.lang.Runnable
    public void run() {
        StatusActivity statusActivity = this.f9a;
        if (statusActivity.z0) {
            statusActivity.k1();
            this.f9a.f74a.postDelayed(this, 1000L);
        }
    }
}
