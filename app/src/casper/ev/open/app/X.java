package casper.ev.open.app;

import android.view.View;
import java.util.List;

/* loaded from: classes.dex */
class X implements View.OnClickListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ List f88a;
    final /* synthetic */ Z b;

    X(Z z, List list) {
        this.b = z;
        this.f88a = list;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        r.u(this.b.d, r.h(this.f88a, 0));
    }
}
