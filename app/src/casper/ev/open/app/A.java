package casper.ev.open.app;

import android.view.View;

/* loaded from: classes.dex */
class A implements View.OnClickListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ StatusActivity f0a;

    A(StatusActivity statusActivity) {
        this.f0a = statusActivity;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        this.f0a.Q0(!this.f0a.q);
    }
}
