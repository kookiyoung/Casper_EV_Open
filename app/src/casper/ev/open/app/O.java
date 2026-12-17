package casper.ev.open.app;

/* loaded from: classes.dex */
class O implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ RunnableC0021f0 f55a;

    O(RunnableC0021f0 runnableC0021f0) {
        this.f55a = runnableC0021f0;
    }

    @Override // java.lang.Runnable
    public void run() {
        String str = this.f55a.b.d.getVisibility() == 0 ? "detail" : this.f55a.b.e.getVisibility() == 0 ? "settings" : "main";
        N0.c(this.f55a.b.getWindow().getDecorView(), M0.c + "/" + str);
    }
}
