package casper.ev.open.app;

/* renamed from: casper.ev.open.app.i0, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class RunnableC0033i0 implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ boolean f129a;
    final /* synthetic */ RunnableC0037j0 b;

    RunnableC0033i0(RunnableC0037j0 runnableC0037j0, boolean z) {
        this.b = runnableC0037j0;
        this.f129a = z;
    }

    @Override // java.lang.Runnable
    public void run() {
        if (!this.f129a) {
            this.b.b.f137a.setLength(0);
            this.b.b.d.run();
            this.b.b.b.setText("비밀번호가 맞지 않습니다.");
            this.b.b.b.setTextColor(StatusActivity.U0);
            return;
        }
        this.b.b.c.dismiss();
        StatusActivity statusActivity = this.b.b.e;
        statusActivity.H = true;
        Runnable runnable = statusActivity.J;
        statusActivity.J = null;
        if (runnable == null) {
            statusActivity.Y0(true);
        } else {
            runnable.run();
            this.b.b.e.F();
        }
    }
}
