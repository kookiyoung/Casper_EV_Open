package casper.ev.open.app;

import android.view.View;

/* renamed from: casper.ev.open.app.p1, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class ViewOnClickListenerC0062p1 implements View.OnClickListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ int f157a;
    final /* synthetic */ VehicleActivity b;

    ViewOnClickListenerC0062p1(VehicleActivity vehicleActivity, int i) {
        this.b = vehicleActivity;
        this.f157a = i;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        this.b.w1(this.f157a);
    }
}
