package casper.ev.open.app;

import android.view.View;

/* loaded from: classes.dex */
class X0 implements View.OnClickListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ int f89a;
    final /* synthetic */ VehicleActivity b;

    X0(VehicleActivity vehicleActivity, int i) {
        this.b = vehicleActivity;
        this.f89a = i;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        this.b.q1("preset", this.f89a);
    }
}
