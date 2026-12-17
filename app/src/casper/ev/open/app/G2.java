package casper.ev.open.app;

import android.view.View;

/* loaded from: classes.dex */
class G2 implements View.OnClickListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ VehicleActivity f29a;
    final /* synthetic */ int b;
    final /* synthetic */ H2 c;

    G2(H2 h2, VehicleActivity vehicleActivity, int i) {
        this.c = h2;
        this.f29a = vehicleActivity;
        this.b = i;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        int i;
        H2 h2 = this.c;
        D2 d2 = h2.c;
        if (d2 == null || (i = this.b) == h2.b) {
            return;
        }
        d2.a(i);
    }
}
