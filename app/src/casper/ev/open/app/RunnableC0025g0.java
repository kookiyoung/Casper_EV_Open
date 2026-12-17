package casper.ev.open.app;

import android.app.Dialog;

/* renamed from: casper.ev.open.app.g0, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class RunnableC0025g0 implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ Dialog f121a;
    final /* synthetic */ StatusActivity b;

    RunnableC0025g0(StatusActivity statusActivity, Dialog dialog) {
        this.b = statusActivity;
        this.f121a = dialog;
    }

    @Override // java.lang.Runnable
    public void run() {
        N0.c(this.f121a.getWindow().getDecorView(), M0.c + "/themes");
    }
}
