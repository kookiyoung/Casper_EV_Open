package casper.ev.open.app;

/* loaded from: classes.dex */
class Q implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ boolean f63a;
    final /* synthetic */ StatusActivity b;

    Q(StatusActivity statusActivity, boolean z) {
        this.b = statusActivity;
        this.f63a = z;
    }

    @Override // java.lang.Runnable
    public void run() {
        this.b.runOnUiThread(new P(this, StatusActivity.J()));
    }
}
