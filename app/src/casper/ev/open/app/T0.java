package casper.ev.open.app;

import android.view.View;

/* loaded from: classes.dex */
class T0 implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ View f76a;
    final /* synthetic */ VehicleActivity b;

    T0(VehicleActivity vehicleActivity, View view) {
        this.b = vehicleActivity;
        this.f76a = view;
    }

    @Override // java.lang.Runnable
    public void run() {
        this.f76a.setLayerType(0, null);
    }
}
