package casper.ev.open.app;

import android.app.Dialog;
import android.view.View;

/* loaded from: classes.dex */
class C0 implements View.OnClickListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ Dialog f10a;
    final /* synthetic */ Runnable b;
    final /* synthetic */ StatusActivity c;

    C0(StatusActivity statusActivity, Dialog dialog, Runnable runnable) {
        this.c = statusActivity;
        this.f10a = dialog;
        this.b = runnable;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        this.f10a.dismiss();
        this.b.run();
    }
}
