package casper.ev.open.app;

import android.view.View;

/* loaded from: classes.dex */
class V0 implements View.OnClickListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ VehicleActivity f82a;

    V0(VehicleActivity vehicleActivity) {
        this.f82a = vehicleActivity;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        this.f82a.a0(-1);
    }
}
