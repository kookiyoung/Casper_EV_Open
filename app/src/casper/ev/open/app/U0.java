package casper.ev.open.app;

import android.widget.FrameLayout;
import android.widget.ImageView;

/* loaded from: classes.dex */
class U0 implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ FrameLayout f79a;
    final /* synthetic */ ImageView b;
    final /* synthetic */ VehicleActivity c;

    U0(VehicleActivity vehicleActivity, FrameLayout frameLayout, ImageView imageView) {
        this.c = vehicleActivity;
        this.f79a = frameLayout;
        this.b = imageView;
    }

    @Override // java.lang.Runnable
    public void run() {
        this.f79a.removeView(this.b);
    }
}
