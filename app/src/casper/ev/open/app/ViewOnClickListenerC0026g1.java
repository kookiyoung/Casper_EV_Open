package casper.ev.open.app;

import android.view.View;

/* renamed from: casper.ev.open.app.g1, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class ViewOnClickListenerC0026g1 implements View.OnClickListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ int f122a;
    final /* synthetic */ VehicleActivity b;

    ViewOnClickListenerC0026g1(VehicleActivity vehicleActivity, int i) {
        this.b = vehicleActivity;
        this.f122a = i;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        this.b.j3.setVisibility(8);
        int i = this.f122a;
        if (i == 11) {
            this.b.A2[11].performClick();
        } else if (i >= 0 && i <= 10) {
            this.b.Z1(i);
        }
    }
}
