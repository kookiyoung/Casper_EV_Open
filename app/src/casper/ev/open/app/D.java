package casper.ev.open.app;

import android.view.View;

/* loaded from: classes.dex */
class D implements View.OnClickListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ StatusActivity f14a;

    D(StatusActivity statusActivity) {
        this.f14a = statusActivity;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        this.f14a.U0(!this.f14a.o);
    }
}
