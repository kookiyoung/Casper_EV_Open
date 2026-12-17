package casper.ev.open.app;

import android.view.View;

/* loaded from: classes.dex */
class F implements View.OnClickListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ StatusActivity f22a;

    F(StatusActivity statusActivity) {
        this.f22a = statusActivity;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        this.f22a.a1(false);
    }
}
