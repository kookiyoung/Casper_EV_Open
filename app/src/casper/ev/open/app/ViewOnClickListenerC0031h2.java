package casper.ev.open.app;

import android.view.View;

/* renamed from: casper.ev.open.app.h2, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class ViewOnClickListenerC0031h2 implements View.OnClickListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ int f127a;
    final /* synthetic */ VehicleActivity b;

    ViewOnClickListenerC0031h2(VehicleActivity vehicleActivity, int i) {
        this.b = vehicleActivity;
        this.f127a = i;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        this.b.i1(this.f127a);
    }
}
