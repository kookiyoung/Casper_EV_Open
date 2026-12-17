package casper.ev.open.app;

import android.view.View;

/* renamed from: casper.ev.open.app.x, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class ViewOnClickListenerC0086x implements View.OnClickListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ StatusActivity f187a;

    ViewOnClickListenerC0086x(StatusActivity statusActivity) {
        this.f187a = statusActivity;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        this.f187a.L0(!MoodBoot.b(this.f187a));
    }
}
