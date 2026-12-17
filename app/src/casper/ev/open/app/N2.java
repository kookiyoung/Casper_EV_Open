package casper.ev.open.app;

import android.view.View;

/* loaded from: classes.dex */
class N2 implements View.OnClickListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ VehicleActivity f54a;
    final /* synthetic */ O2 b;

    N2(O2 o2, VehicleActivity vehicleActivity) {
        this.b = o2;
        this.f54a = vehicleActivity;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        Runnable runnable = this.b.d;
        if (runnable != null) {
            runnable.run();
        }
    }
}
