package casper.ev.open.app;

import android.view.View;
import android.widget.TextView;

/* renamed from: casper.ev.open.app.l0, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class ViewOnClickListenerC0045l0 implements View.OnClickListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ String f141a;
    final /* synthetic */ StringBuilder b;
    final /* synthetic */ TextView c;
    final /* synthetic */ Runnable d;
    final /* synthetic */ Runnable e;
    final /* synthetic */ StatusActivity f;

    ViewOnClickListenerC0045l0(StatusActivity statusActivity, String str, StringBuilder sb, TextView textView, Runnable runnable, Runnable runnable2) {
        this.f = statusActivity;
        this.f141a = str;
        this.b = sb;
        this.c = textView;
        this.d = runnable;
        this.e = runnable2;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        if (this.f141a.equals("지우기")) {
            this.b.setLength(0);
        } else if (this.f141a.equals("⌫")) {
            if (this.b.length() > 0) {
                this.b.setLength(this.b.length() - 1);
            }
        } else if (this.b.length() < 4) {
            this.b.append(this.f141a);
        }
        this.c.setText("비밀번호를 입력하세요.");
        this.c.setTextColor(StatusActivity.L0);
        this.d.run();
        if (this.b.length() == 4) {
            this.e.run();
        }
    }
}
