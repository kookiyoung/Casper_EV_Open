package casper.ev.open.app;

import android.view.View;

/* loaded from: classes.dex */
class F0 implements View.OnClickListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ StatusActivity f23a;

    F0(StatusActivity statusActivity) {
        this.f23a = statusActivity;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        this.f23a.a1(true);
    }
}
