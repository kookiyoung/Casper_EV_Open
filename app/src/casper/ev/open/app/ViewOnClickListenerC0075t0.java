package casper.ev.open.app;

import android.view.View;

/* renamed from: casper.ev.open.app.t0, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class ViewOnClickListenerC0075t0 implements View.OnClickListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ StatusActivity f172a;

    ViewOnClickListenerC0075t0(StatusActivity statusActivity) {
        this.f172a = statusActivity;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        StatusActivity statusActivity = this.f172a;
        if (statusActivity.S) {
            statusActivity.c("무선 CarPlay · Android Auto가 켜져 있어 Wi-Fi 연결을 쓸 수 없습니다(무선을 끄면 열림)", StatusActivity.T0);
        } else {
            statusActivity.f0();
        }
    }
}
