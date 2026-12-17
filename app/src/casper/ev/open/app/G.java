package casper.ev.open.app;

import android.view.View;

/* loaded from: classes.dex */
class G implements View.OnClickListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ StatusActivity f26a;

    G(StatusActivity statusActivity) {
        this.f26a = statusActivity;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        this.f26a.y(!this.f26a.S);
    }
}
