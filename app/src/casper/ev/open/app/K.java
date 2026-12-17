package casper.ev.open.app;

/* loaded from: classes.dex */
class K implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ StatusActivity f42a;

    K(StatusActivity statusActivity) {
        this.f42a = statusActivity;
    }

    @Override // java.lang.Runnable
    public void run() {
        this.f42a.V0(true);
    }
}
