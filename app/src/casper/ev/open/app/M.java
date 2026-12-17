package casper.ev.open.app;

/* loaded from: classes.dex */
class M implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ StatusActivity f48a;

    M(StatusActivity statusActivity) {
        this.f48a = statusActivity;
    }

    @Override // java.lang.Runnable
    public void run() {
        this.f48a.S0(true);
    }
}
