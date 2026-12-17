package casper.ev.open.app;

import android.view.View;

/* loaded from: classes.dex */
class W implements View.OnClickListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ StatusActivity f85a;

    W(StatusActivity statusActivity) {
        this.f85a = statusActivity;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        r.y(this.f85a);
    }
}
