package casper.ev.open.app;

import android.view.View;

/* loaded from: classes.dex */
class I0 implements View.OnClickListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ StatusActivity f35a;

    I0(StatusActivity statusActivity) {
        this.f35a = statusActivity;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        this.f35a.finish();
    }
}
