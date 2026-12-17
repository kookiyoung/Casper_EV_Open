package casper.ev.open.app;

import android.app.Dialog;
import android.view.View;

/* renamed from: casper.ev.open.app.a0, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class ViewOnClickListenerC0001a0 implements View.OnClickListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ Dialog f97a;
    final /* synthetic */ StatusActivity b;

    ViewOnClickListenerC0001a0(StatusActivity statusActivity, Dialog dialog) {
        this.b = statusActivity;
        this.f97a = dialog;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        this.f97a.dismiss();
    }
}
