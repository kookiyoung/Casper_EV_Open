package casper.ev.open.app;

import android.view.View;

/* loaded from: classes.dex */
class I implements View.OnClickListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ StatusActivity f34a;

    I(StatusActivity statusActivity) {
        this.f34a = statusActivity;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        this.f34a.R0(!this.f34a.Q);
    }
}
