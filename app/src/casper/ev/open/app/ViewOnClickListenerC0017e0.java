package casper.ev.open.app;

import android.app.Dialog;
import android.view.View;

/* renamed from: casper.ev.open.app.e0, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class ViewOnClickListenerC0017e0 implements View.OnClickListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ Dialog f113a;
    final /* synthetic */ String b;
    final /* synthetic */ StatusActivity c;

    ViewOnClickListenerC0017e0(StatusActivity statusActivity, Dialog dialog, String str) {
        this.c = statusActivity;
        this.f113a = dialog;
        this.b = str;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        this.f113a.dismiss();
        if (this.b.equals(M0.c)) {
            return;
        }
        this.c.T0(this.b);
    }
}
