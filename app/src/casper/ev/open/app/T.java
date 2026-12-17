package casper.ev.open.app;

import java.util.List;

/* loaded from: classes.dex */
class T implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ L0 f75a;
    final /* synthetic */ StatusActivity b;

    T(StatusActivity statusActivity, L0 l0) {
        this.b = statusActivity;
        this.f75a = l0;
    }

    @Override // java.lang.Runnable
    public void run() {
        List list;
        Throwable th;
        String str;
        String str2 = null;
        try {
            list = r.f();
        } catch (Throwable th2) {
            list = null;
            th = th2;
        }
        try {
            if (list.isEmpty()) {
                str2 = "기사가 없습니다";
            }
        } catch (Throwable th3) {
            th = th3;
            StringBuilder sb = new StringBuilder();
            sb.append(th.getClass().getSimpleName());
            if (th.getMessage() != null) {
                str = ": " + th.getMessage();
            } else {
                str = "";
            }
            sb.append(str);
            str2 = sb.toString();
            this.b.f74a.post(new S(this, list, str2));
        }
        this.b.f74a.post(new S(this, list, str2));
    }
}
