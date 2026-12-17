package casper.ev.open.app;

import android.widget.Toast;

/* loaded from: classes.dex */
class U1 implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ String f80a;
    final /* synthetic */ V1 b;

    U1(V1 v1, String str) {
        this.b = v1;
        this.f80a = str;
    }

    @Override // java.lang.Runnable
    public void run() {
        String str;
        String str2 = this.f80a;
        if (str2 == null || !str2.equals("ok")) {
            VehicleActivity vehicleActivity = this.b.e;
            StringBuilder sb = new StringBuilder();
            sb.append("차에 전달하지 못했습니다");
            if (this.f80a == null) {
                str = " (차량 모드 응답 없음)";
            } else {
                str = " (" + this.f80a + ")";
            }
            sb.append(str);
            Toast.makeText(vehicleActivity, sb.toString(), 0).show();
        }
        VehicleActivity vehicleActivity2 = this.b.e;
        vehicleActivity2.f84a.removeCallbacks(vehicleActivity2.V6);
        VehicleActivity vehicleActivity3 = this.b.e;
        vehicleActivity3.f84a.postDelayed(vehicleActivity3.V6, 400L);
    }
}
