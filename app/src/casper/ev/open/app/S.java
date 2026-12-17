package casper.ev.open.app;

import java.util.List;

/* loaded from: classes.dex */
class S implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ List f70a;
    final /* synthetic */ String b;
    final /* synthetic */ T c;

    S(T t, List list, String str) {
        this.c = t;
        this.f70a = list;
        this.b = str;
    }

    @Override // java.lang.Runnable
    public void run() {
        List list = this.f70a;
        if (list != null && this.b == null) {
            StatusActivity statusActivity = this.c.b;
            statusActivity.F0 = list;
            statusActivity.G0 = System.currentTimeMillis();
        }
        L0 l0 = this.c.f75a;
        String str = this.b;
        l0.a(str == null ? this.f70a : null, str);
    }
}
