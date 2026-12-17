package casper.ev.open.app;

import android.view.View;

/* loaded from: classes.dex */
class W1 implements View.OnClickListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ VehicleActivity f87a;

    W1(VehicleActivity vehicleActivity) {
        this.f87a = vehicleActivity;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        VehicleActivity vehicleActivity = this.f87a;
        boolean[] zArr = vehicleActivity.I6;
        if (view == vehicleActivity.p5) {
            if (zArr[0]) {
                return;
            }
            zArr[0] = true;
            vehicleActivity.D1(1, 65, 8, 1);
            return;
        }
        if (view == vehicleActivity.r5) {
            boolean z = !zArr[1];
            zArr[1] = z;
            vehicleActivity.D1(1, 65, 24, z ? 1 : 0);
            return;
        }
        if (view == vehicleActivity.t5) {
            boolean z2 = !zArr[2];
            zArr[2] = z2;
            vehicleActivity.D1(1, 65, 10, z2 ? 1 : 4);
            return;
        }
        if (view == vehicleActivity.u5) {
            boolean z3 = !zArr[3];
            zArr[3] = z3;
            vehicleActivity.D1(2, 15, z3 ? 1 : 0, 0);
            return;
        }
        if (view == vehicleActivity.v5) {
            if (zArr[4]) {
                return;
            }
            zArr[4] = true;
            vehicleActivity.D1(1, 65, 51, 1);
            return;
        }
        if (view == vehicleActivity.o5) {
            boolean z4 = !zArr[5];
            zArr[5] = z4;
            vehicleActivity.D1(1, 65, 9, z4 ? 1 : 4);
            return;
        }
        if (view == vehicleActivity.q5) {
            int i = vehicleActivity.J6 != 1 ? 1 : 2;
            vehicleActivity.J6 = i;
            vehicleActivity.D1(1, 65, 11, i == 1 ? 1 : 4);
            return;
        }
        if (view == vehicleActivity.s5) {
            boolean z5 = !zArr[7];
            zArr[7] = z5;
            vehicleActivity.D1(1, 65, 7, z5 ? 1 : 0);
            return;
        }
        if (view == vehicleActivity.Y4) {
            vehicleActivity.K6 = VehicleActivity.u1(vehicleActivity.K6, true);
            VehicleActivity vehicleActivity2 = this.f87a;
            vehicleActivity2.D1(2, 30, vehicleActivity2.K6, 0);
            return;
        }
        if (view == vehicleActivity.Z4) {
            vehicleActivity.L6 = VehicleActivity.u1(vehicleActivity.L6, true);
            VehicleActivity vehicleActivity3 = this.f87a;
            vehicleActivity3.D1(2, 31, vehicleActivity3.L6, 0);
            return;
        }
        if (view == vehicleActivity.a5) {
            vehicleActivity.K6 = VehicleActivity.u1(vehicleActivity.K6, false);
            VehicleActivity vehicleActivity4 = this.f87a;
            vehicleActivity4.D1(2, 30, vehicleActivity4.K6, 0);
        } else if (view == vehicleActivity.b5) {
            vehicleActivity.L6 = VehicleActivity.u1(vehicleActivity.L6, false);
            VehicleActivity vehicleActivity5 = this.f87a;
            vehicleActivity5.D1(2, 31, vehicleActivity5.L6, 0);
        } else if (view == vehicleActivity.c5) {
            int i2 = vehicleActivity.M6 == 1 ? 0 : 1;
            vehicleActivity.M6 = i2;
            vehicleActivity.D1(2, 16, i2, 0);
        }
    }
}
