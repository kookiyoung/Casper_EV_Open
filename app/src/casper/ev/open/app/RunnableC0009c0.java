package casper.ev.open.app;

import android.app.Dialog;
import android.widget.ImageView;
import android.widget.TextView;

/* renamed from: casper.ev.open.app.c0, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class RunnableC0009c0 implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ C0060p f105a;
    final /* synthetic */ Dialog b;
    final /* synthetic */ TextView c;
    final /* synthetic */ ImageView d;
    final /* synthetic */ StatusActivity e;

    RunnableC0009c0(StatusActivity statusActivity, C0060p c0060p, Dialog dialog, TextView textView, ImageView imageView) {
        this.e = statusActivity;
        this.f105a = c0060p;
        this.b = dialog;
        this.c = textView;
        this.d = imageView;
    }

    @Override // java.lang.Runnable
    public void run() {
        String str;
        try {
            str = r.g(this.f105a.d);
        } catch (Throwable unused) {
            str = null;
        }
        if (str == null || str.length() <= 40) {
            str = this.f105a.b.length() > 0 ? this.f105a.b : "본문을 받지 못했습니다.";
        }
        this.e.f74a.post(new RunnableC0005b0(this, str, r.m(this.e, this.f105a.e)));
    }
}
