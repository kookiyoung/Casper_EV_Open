package casper.ev.open.app;

/* renamed from: casper.ev.open.app.q0, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class RunnableC0065q0 implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ ViewOnClickListenerC0068r0 f160a;

    RunnableC0065q0(ViewOnClickListenerC0068r0 viewOnClickListenerC0068r0) {
        this.f160a = viewOnClickListenerC0068r0;
    }

    @Override // java.lang.Runnable
    public void run() {
        this.f160a.f164a.f74a.post(new RunnableC0061p0(this, r.p(this.f160a.f164a)));
    }
}
