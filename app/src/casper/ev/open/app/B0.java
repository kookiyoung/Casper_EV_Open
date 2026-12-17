package casper.ev.open.app;

import android.app.Dialog;
import android.view.View;

/* loaded from: classes.dex */
class B0 implements View.OnClickListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ Dialog f6a;
    final /* synthetic */ StatusActivity b;

    B0(StatusActivity statusActivity, Dialog dialog) {
        this.b = statusActivity;
        this.f6a = dialog;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        this.f6a.dismiss();
    }
}
