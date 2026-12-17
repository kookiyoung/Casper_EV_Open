package casper.ev.open.app;

import android.app.Dialog;
import android.widget.TextView;

/* renamed from: casper.ev.open.app.k0, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class RunnableC0041k0 implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ StringBuilder f137a;
    final /* synthetic */ TextView b;
    final /* synthetic */ Dialog c;
    final /* synthetic */ Runnable d;
    final /* synthetic */ StatusActivity e;

    RunnableC0041k0(StatusActivity statusActivity, StringBuilder sb, TextView textView, Dialog dialog, Runnable runnable) {
        this.e = statusActivity;
        this.f137a = sb;
        this.b = textView;
        this.c = dialog;
        this.d = runnable;
    }

    @Override // java.lang.Runnable
    public void run() {
        if (this.f137a.length() == 0) {
            this.b.setText("비밀번호를 입력하세요.");
            this.b.setTextColor(StatusActivity.T0);
        } else {
            String sb = this.f137a.toString();
            this.b.setText("확인하는 중…");
            this.b.setTextColor(StatusActivity.L0);
            new Thread(new RunnableC0037j0(this, sb)).start();
        }
    }
}
