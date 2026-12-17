package casper.ev.open.app;

import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;

/* loaded from: classes.dex */
class X1 implements View.OnTouchListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ VehicleActivity f90a;

    X1(VehicleActivity vehicleActivity) {
        this.f90a = vehicleActivity;
    }

    @Override // android.view.View.OnTouchListener
    public boolean onTouch(View view, MotionEvent motionEvent) {
        int b = this.f90a.w5.b(motionEvent.getX());
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked == 0 || actionMasked == 2) {
            view.getParent().requestDisallowInterceptTouchEvent(true);
            VehicleActivity vehicleActivity = this.f90a;
            vehicleActivity.F2 = true;
            vehicleActivity.O6 = SystemClock.uptimeMillis();
            this.f90a.w5.a(b);
        } else if (actionMasked == 1) {
            this.f90a.w5.a(b);
            this.f90a.D1(1, 65, 5, b + 1);
        }
        return true;
    }
}
