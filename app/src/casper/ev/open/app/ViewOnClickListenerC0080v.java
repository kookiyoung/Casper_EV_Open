package casper.ev.open.app;

import android.view.View;

/* renamed from: casper.ev.open.app.v, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class ViewOnClickListenerC0080v implements View.OnClickListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ StatusActivity f179a;

    ViewOnClickListenerC0080v(StatusActivity statusActivity) {
        this.f179a = statusActivity;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        StatusActivity statusActivity = this.f179a;
        statusActivity.J = null;
        statusActivity.k();
    }
}
