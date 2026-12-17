package casper.ev.open.app;

/* loaded from: classes.dex */
class A0 implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ StatusActivity f1a;

    A0(StatusActivity statusActivity) {
        this.f1a = statusActivity;
    }

    @Override // java.lang.Runnable
    public void run() {
        this.f1a.V0(false);
        StatusActivity statusActivity = this.f1a;
        if (statusActivity.S) {
            return;
        }
        if (!statusActivity.E1("wadb.conf", "wadb=1\n")) {
            this.f1a.c("설정을 저장하지 못했습니다.", StatusActivity.U0);
        } else {
            this.f1a.c("무선 CarPlay · Android Auto를 껐습니다. 재부팅하면 Wi-Fi ADB가 열립니다.", StatusActivity.S0);
            this.f1a.k1();
        }
    }
}
