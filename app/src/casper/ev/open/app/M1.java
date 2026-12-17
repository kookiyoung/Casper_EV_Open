package casper.ev.open.app;

import android.widget.Toast;

/* loaded from: classes.dex */
class M1 implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ int f50a;
    final /* synthetic */ N1 b;

    M1(N1 n1, int i) {
        this.b = n1;
        this.f50a = i;
    }

    @Override // java.lang.Runnable
    public void run() {
        if (this.f50a != 0) {
            Toast.makeText(this.b.e, "차에 전달하지 못했습니다", 0).show();
        }
        VehicleActivity vehicleActivity = this.b.e;
        vehicleActivity.D6 = 0L;
        vehicleActivity.f84a.removeCallbacks(vehicleActivity.G6);
        VehicleActivity vehicleActivity2 = this.b.e;
        vehicleActivity2.f84a.postDelayed(vehicleActivity2.G6, 2600L);
    }
}
