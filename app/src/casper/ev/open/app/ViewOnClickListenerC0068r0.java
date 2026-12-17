package casper.ev.open.app;

import android.view.View;

/* renamed from: casper.ev.open.app.r0, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class ViewOnClickListenerC0068r0 implements View.OnClickListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ StatusActivity f164a;

    ViewOnClickListenerC0068r0(StatusActivity statusActivity) {
        this.f164a = statusActivity;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        r.z(this.f164a);
        this.f164a.b("연합뉴스 음성을 받는 중입니다");
        new Thread(new RunnableC0065q0(this), "evl-news-play").start();
    }
}
