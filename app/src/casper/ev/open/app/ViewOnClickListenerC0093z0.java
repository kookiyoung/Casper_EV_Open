package casper.ev.open.app;

import android.view.View;

/* renamed from: casper.ev.open.app.z0, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class ViewOnClickListenerC0093z0 implements View.OnClickListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ StatusActivity f196a;

    ViewOnClickListenerC0093z0(StatusActivity statusActivity) {
        this.f196a = statusActivity;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        this.f196a.u("지금 재부팅할까요?", "헤드유닛이 1~2분 꺼졌다 켜집니다.", "재부팅", new RunnableC0090y0(this));
    }
}
