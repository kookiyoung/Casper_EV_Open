package casper.ev.open.app;

import android.view.View;

/* loaded from: classes.dex */
class B implements View.OnClickListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ StatusActivity f5a;

    B(StatusActivity statusActivity) {
        this.f5a = statusActivity;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        this.f5a.K0(!this.f5a.s);
    }
}
