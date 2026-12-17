package casper.ev.open.app;

import android.widget.LinearLayout;

/* loaded from: classes.dex */
class A1 extends LinearLayout.LayoutParams {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ VehicleActivity f2a;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    A1(VehicleActivity vehicleActivity, int i, int i2) {
        super(i, i2);
        this.f2a = vehicleActivity;
        ((LinearLayout.LayoutParams) this).topMargin = vehicleActivity.n0(10.0f);
    }
}
