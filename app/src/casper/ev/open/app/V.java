package casper.ev.open.app;

import android.app.Dialog;
import android.view.View;

/* loaded from: classes.dex */
class V implements View.OnClickListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ Dialog f81a;
    final /* synthetic */ StatusActivity b;

    V(StatusActivity statusActivity, Dialog dialog) {
        this.b = statusActivity;
        this.f81a = dialog;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        this.f81a.dismiss();
    }
}
