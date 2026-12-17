package casper.ev.open.app;

import android.widget.TextView;

/* renamed from: casper.ev.open.app.p0, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class RunnableC0061p0 implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ String f156a;
    final /* synthetic */ RunnableC0065q0 b;

    RunnableC0061p0(RunnableC0065q0 runnableC0065q0, String str) {
        this.b = runnableC0065q0;
        this.f156a = str;
    }

    @Override // java.lang.Runnable
    public void run() {
        StatusActivity statusActivity = this.b.f160a.f164a;
        String str = this.f156a;
        if (str == null) {
            str = "연합뉴스 음성을 재생합니다. (멈춤: 관리자 닫기)";
        }
        statusActivity.b(str);
        StatusActivity statusActivity2 = this.b.f160a.f164a;
        TextView textView = statusActivity2.E0;
        if (textView != null) {
            textView.setText(statusActivity2.I0());
        }
    }
}
