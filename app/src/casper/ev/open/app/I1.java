package casper.ev.open.app;

import android.view.ViewTreeObserver;
import android.widget.FrameLayout;

/* loaded from: classes.dex */
class I1 implements ViewTreeObserver.OnPreDrawListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ FrameLayout f36a;
    final /* synthetic */ Runnable b;
    final /* synthetic */ VehicleActivity c;

    I1(VehicleActivity vehicleActivity, FrameLayout frameLayout, Runnable runnable) {
        this.c = vehicleActivity;
        this.f36a = frameLayout;
        this.b = runnable;
    }

    @Override // android.view.ViewTreeObserver.OnPreDrawListener
    public boolean onPreDraw() {
        this.f36a.getViewTreeObserver().removeOnPreDrawListener(this);
        VehicleActivity.r2("first frame", this.c.B2);
        this.c.f84a.post(this.b);
        return true;
    }
}
