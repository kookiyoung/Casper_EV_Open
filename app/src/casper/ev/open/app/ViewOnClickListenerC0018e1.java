package casper.ev.open.app;

import android.view.View;

/* renamed from: casper.ev.open.app.e1, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class ViewOnClickListenerC0018e1 implements View.OnClickListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ VehicleActivity f114a;

    ViewOnClickListenerC0018e1(VehicleActivity vehicleActivity) {
        this.f114a = vehicleActivity;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        VehicleActivity vehicleActivity = this.f114a;
        vehicleActivity.Z1(vehicleActivity.k == 0 ? 0 : vehicleActivity.i3);
    }
}
