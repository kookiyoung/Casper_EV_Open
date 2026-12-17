package casper.ev.open.app;

import android.view.View;

/* loaded from: classes.dex */
class H implements View.OnClickListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ StatusActivity f30a;

    H(StatusActivity statusActivity) {
        this.f30a = statusActivity;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        this.f30a.x(!this.f30a.E);
    }
}
