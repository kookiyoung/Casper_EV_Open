package casper.ev.open.app;

import android.view.View;

/* renamed from: casper.ev.open.app.m1, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class ViewOnLayoutChangeListenerC0050m1 implements View.OnLayoutChangeListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ View[] f146a;
    final /* synthetic */ View[] b;
    final /* synthetic */ VehicleActivity c;

    ViewOnLayoutChangeListenerC0050m1(VehicleActivity vehicleActivity, View[] viewArr, View[] viewArr2) {
        this.c = vehicleActivity;
        this.f146a = viewArr;
        this.b = viewArr2;
    }

    @Override // android.view.View.OnLayoutChangeListener
    public void onLayoutChange(View view, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
        this.c.B1(view, this.f146a, this.b);
    }
}
