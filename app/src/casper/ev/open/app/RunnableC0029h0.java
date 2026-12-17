package casper.ev.open.app;

import android.widget.TextView;

/* renamed from: casper.ev.open.app.h0, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class RunnableC0029h0 implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ StringBuilder f125a;
    final /* synthetic */ TextView b;
    final /* synthetic */ StatusActivity c;

    RunnableC0029h0(StatusActivity statusActivity, StringBuilder sb, TextView textView) {
        this.c = statusActivity;
        this.f125a = sb;
        this.b = textView;
    }

    @Override // java.lang.Runnable
    public void run() {
        StringBuilder sb = new StringBuilder();
        int i = 0;
        while (i < this.f125a.length()) {
            sb.append(i == 0 ? "●" : " ●");
            i++;
        }
        this.b.setText(sb.length() == 0 ? " " : sb.toString());
    }
}
