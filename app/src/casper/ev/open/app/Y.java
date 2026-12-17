package casper.ev.open.app;

import android.view.View;
import java.util.List;

/* loaded from: classes.dex */
class Y implements View.OnClickListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ List f91a;
    final /* synthetic */ int b;
    final /* synthetic */ Z c;

    Y(Z z, List list, int i) {
        this.c = z;
        this.f91a = list;
        this.b = i;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        this.c.d.j((C0060p) this.f91a.get(this.b));
    }
}
