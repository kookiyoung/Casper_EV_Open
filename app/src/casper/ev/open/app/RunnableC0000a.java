package casper.ev.open.app;

/* renamed from: casper.ev.open.app.a, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class RunnableC0000a implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ AmbientService f96a;

    RunnableC0000a(AmbientService ambientService) {
        this.f96a = ambientService;
    }

    @Override // java.lang.Runnable
    public void run() {
        this.f96a.f();
    }
}
