package casper.ev.open.app;

import android.widget.LinearLayout;

/* loaded from: classes.dex */
class B1 extends LinearLayout.LayoutParams {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ VehicleActivity f7a;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    B1(VehicleActivity vehicleActivity, int i, int i2) {
        super(i, i2);
        this.f7a = vehicleActivity;
        ((LinearLayout.LayoutParams) this).topMargin = vehicleActivity.n0(10.0f);
    }
}
