package casper.ev.open.app;

import android.widget.LinearLayout;

/* loaded from: classes.dex */
class C1 extends LinearLayout.LayoutParams {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ VehicleActivity f11a;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    C1(VehicleActivity vehicleActivity, int i, int i2, float f) {
        super(i, i2, f);
        this.f11a = vehicleActivity;
        ((LinearLayout.LayoutParams) this).topMargin = vehicleActivity.n0(14.0f);
    }
}
