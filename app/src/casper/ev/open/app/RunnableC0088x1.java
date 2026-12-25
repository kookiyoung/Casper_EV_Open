package casper.ev.open.app;

import android.view.View;
import android.widget.LinearLayout;

/* renamed from: casper.ev.open.app.x1, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class RunnableC0088x1 implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ LinearLayout f189a;
    final /* synthetic */ LinearLayout.LayoutParams b;
    final /* synthetic */ int c;
    final /* synthetic */ VehicleActivity d;

    RunnableC0088x1(VehicleActivity vehicleActivity, LinearLayout linearLayout, LinearLayout.LayoutParams layoutParams, int i) {
        this.d = vehicleActivity;
        this.f189a = linearLayout;
        this.b = layoutParams;
        this.c = i;
    }

    @Override // java.lang.Runnable
    public void run() {
        VehicleActivity vehicleActivity = this.d;
        vehicleActivity.e = vehicleActivity.p();
        VehicleActivity vehicleActivity2 = this.d;
        vehicleActivity2.v4 = vehicleActivity2.o();
        VehicleActivity vehicleActivity3 = this.d;
        vehicleActivity3.f = vehicleActivity3.n();
        VehicleActivity vehicleActivity4 = this.d;
        vehicleActivity4.c2 = vehicleActivity4.v();
        VehicleActivity vehicleActivity5 = this.d;
        vehicleActivity5.d2 = vehicleActivity5.q();
        VehicleActivity vehicleActivity6 = this.d;
        vehicleActivity6.J2 = vehicleActivity6.t();
        VehicleActivity vehicleActivity7 = this.d;
        vehicleActivity7.d4 = vehicleActivity7.u();
        VehicleActivity vehicleActivity8 = this.d;
        vehicleActivity8.o6 = vehicleActivity8.r();
        VehicleActivity vehicleActivity9 = this.d;
        vehicleActivity9.eqPage = vehicleActivity9.oEqTab();
        vehicleActivity9.oInspect();
        vehicleActivity9.logPage = vehicleActivity9.oDrivingLog();
        View[] viewArr = {vehicleActivity9.e, vehicleActivity9.v4, vehicleActivity9.d4, vehicleActivity9.J2, vehicleActivity9.eqPage, vehicleActivity9.o6, vehicleActivity9.d2, vehicleActivity9.c2, vehicleActivity9.f, vehicleActivity9.logPage};
        vehicleActivity9.W1();
        for (int i = 0; i < 10; i++) {
            View view = viewArr[i];
            view.setVisibility(8);
            this.f189a.addView(view, new LinearLayout.LayoutParams(this.b));
        }
        VehicleActivity vehicleActivity10 = this.d;
        vehicleActivity10.S6 = true;
        VehicleActivity.r2("tabs built", vehicleActivity10.B2);
        int targetTab = this.d.pendingNewTab >= 0 ? this.d.pendingNewTab : this.c;
        this.d.pendingNewTab = -1;
        this.d.Z1(targetTab);
        if (this.d.b) {
            this.d.U1();
            VehicleActivity vehicleActivity11 = this.d;
            vehicleActivity11.f84a.removeCallbacks(vehicleActivity11.V6);
            VehicleActivity vehicleActivity12 = this.d;
            vehicleActivity12.f84a.post(vehicleActivity12.V6);
        }
        this.d.e();
    }
}
