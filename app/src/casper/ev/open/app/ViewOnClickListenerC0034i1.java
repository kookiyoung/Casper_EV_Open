package casper.ev.open.app;

import android.view.View;

/* renamed from: casper.ev.open.app.i1, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class ViewOnClickListenerC0034i1 implements View.OnClickListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ int f130a;
    final /* synthetic */ VehicleActivity b;

    ViewOnClickListenerC0034i1(VehicleActivity vehicleActivity, int i) {
        this.b = vehicleActivity;
        this.f130a = i;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        this.b.i1(this.f130a);
    }
}
