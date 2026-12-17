package casper.ev.open.app;

import android.content.Intent;
import android.view.View;

/* loaded from: classes.dex */
class S0 implements View.OnClickListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ VehicleActivity f71a;

    S0(VehicleActivity vehicleActivity) {
        this.f71a = vehicleActivity;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        int i = "1".equals(VehicleActivity.j2("sys.evl.aa")) ? 116 : "1".equals(VehicleActivity.j2("sys.evl.cp")) ? 115 : 0;
        String W = i > 0 ? VehicleActivity.W(3, 0, i, 0) : null;
        if (W == null || !W.equals("ok")) {
            try {
                this.f71a.startActivity(new Intent("android.intent.action.MAIN").addCategory("android.intent.category.HOME").addFlags(268435456));
            } catch (Throwable unused) {
            }
        }
        try {
            try {
                this.f71a.finish();
            } catch (Throwable unused2) {
                this.f71a.moveTaskToBack(true);
            }
        } catch (Throwable unused3) {
        }
    }
}
