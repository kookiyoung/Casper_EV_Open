package casper.ev.open.app;

import java.util.List;

/* loaded from: classes.dex */
class U implements L0 {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ StatusActivity f78a;

    U(StatusActivity statusActivity) {
        this.f78a = statusActivity;
    }

    @Override // casper.ev.open.app.L0
    public void a(List list, String str) {
        if (list == null) {
            this.f78a.b("뉴스를 받지 못했습니다(" + str + ").");
            return;
        }
        r.u(this.f78a, "주요 뉴스입니다. " + r.i(list, 3));
        this.f78a.b("헤드라인 3개를 읽습니다.");
    }
}
