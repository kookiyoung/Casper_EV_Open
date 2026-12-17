package casper.ev.open.app;

/* renamed from: casper.ev.open.app.b2, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class RunnableC0007b2 implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ RunnableC0011c2 f103a;

    RunnableC0007b2(RunnableC0011c2 runnableC0011c2) {
        this.f103a = runnableC0011c2;
    }

    @Override // java.lang.Runnable
    public void run() {
        try {
            this.f103a.f107a.c2();
        } finally {
            this.f103a.f107a.W6 = false;
        }
    }
}
