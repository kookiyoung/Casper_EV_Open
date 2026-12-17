package casper.ev.open.app;

import android.view.View;

/* loaded from: classes.dex */
class Z0 implements View.OnClickListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ String[] f94a;
    final /* synthetic */ int b;
    final /* synthetic */ VehicleActivity c;

    Z0(VehicleActivity vehicleActivity, String[] strArr, int i) {
        this.c = vehicleActivity;
        this.f94a = strArr;
        this.b = i;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        this.c.r1(this.f94a[this.b]);
    }
}
