package casper.ev.open.app;

import android.widget.LinearLayout;

/* renamed from: casper.ev.open.app.z1, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class C0094z1 extends LinearLayout.LayoutParams {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ VehicleActivity f197a;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    C0094z1(VehicleActivity vehicleActivity, int i, int i2) {
        super(i, i2);
        this.f197a = vehicleActivity;
        ((LinearLayout.LayoutParams) this).topMargin = vehicleActivity.n0(10.0f);
    }
}
