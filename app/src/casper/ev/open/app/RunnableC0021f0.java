package casper.ev.open.app;

import android.content.Intent;

/* renamed from: casper.ev.open.app.f0, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class RunnableC0021f0 implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ Intent f117a;
    final /* synthetic */ StatusActivity b;

    RunnableC0021f0(StatusActivity statusActivity, Intent intent) {
        this.b = statusActivity;
        this.f117a = intent;
    }

    @Override // java.lang.Runnable
    public void run() {
        if (this.f117a.getBooleanExtra("detail", false)) {
            this.b.Z0(true);
        }
        if (this.f117a.getBooleanExtra("pick", false)) {
            this.b.k0();
        } else {
            this.b.f74a.postDelayed(new O(this), 1200L);
        }
    }
}
