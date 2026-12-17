package casper.ev.open.app;

import android.app.Dialog;
import android.view.View;

/* renamed from: casper.ev.open.app.m0, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class ViewOnClickListenerC0049m0 implements View.OnClickListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ Dialog f145a;
    final /* synthetic */ StatusActivity b;

    ViewOnClickListenerC0049m0(StatusActivity statusActivity, Dialog dialog) {
        this.b = statusActivity;
        this.f145a = dialog;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        this.b.J = null;
        this.f145a.dismiss();
    }
}
