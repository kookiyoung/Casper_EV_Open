package casper.ev.open.app;

/* loaded from: classes.dex */
class Y1 implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ String f92a;
    final /* synthetic */ Z1 b;

    Y1(Z1 z1, String str) {
        this.b = z1;
        this.f92a = str;
    }

    @Override // java.lang.Runnable
    public void run() {
        if (this.b.f95a.f107a.b) {
            this.b.f95a.f107a.S1(this.f92a);
        }
    }
}
