package casper.ev.open.app;

import android.view.View;

/* renamed from: casper.ev.open.app.s0, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class ViewOnClickListenerC0072s0 implements View.OnClickListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ StatusActivity f168a;

    ViewOnClickListenerC0072s0(StatusActivity statusActivity) {
        this.f168a = statusActivity;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        r.w(this.f168a, !r.b(this.f168a));
        StatusActivity statusActivity = this.f168a;
        statusActivity.h1(statusActivity.D0, r.b(statusActivity));
        StatusActivity statusActivity2 = this.f168a;
        statusActivity2.b(r.b(statusActivity2) ? "시동 브리핑을 켰습니다. 다음 시동 1분 뒤 날씨와 헤드라인 3개를 읽습니다." : "시동 브리핑을 껐습니다.");
    }
}
