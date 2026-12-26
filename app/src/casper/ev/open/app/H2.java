package casper.ev.open.app;

import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.widget.LinearLayout;
import android.widget.TextView;

/* loaded from: classes.dex */
final class H2 extends LinearLayout {

    /* renamed from: a, reason: collision with root package name */
    final TextView[] f33a;
    int b;
    D2 c;
    final /* synthetic */ VehicleActivity d;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    H2(VehicleActivity vehicleActivity, String[] strArr, boolean z) {
        super(vehicleActivity);
        this.d = vehicleActivity;
        this.b = -1;
        setOrientation(z ? 1 : 0);
        if (!z) {
            setBackgroundDrawable(vehicleActivity.J1(VehicleActivity.s7, 0, 24));
            setPadding(vehicleActivity.n0(3.0f), vehicleActivity.n0(3.0f), vehicleActivity.n0(3.0f), vehicleActivity.n0(3.0f));
        }
        this.f33a = new TextView[strArr.length];
        for (int i = 0; i < strArr.length; i++) {
            TextView m2 = vehicleActivity.m2(16.0f, VehicleActivity.g7, false);
            m2.setText(strArr[i]);
            m2.setGravity(z ? 16 : 17);
            if (z) {
                m2.setPadding(vehicleActivity.n0(20.0f), 0, vehicleActivity.n0(12.0f), 0);
            }
            m2.setClickable(true);
            m2.setOnClickListener(new G2(this, vehicleActivity, i));
            this.f33a[i] = m2;
            LinearLayout.LayoutParams layoutParams = z ? new LinearLayout.LayoutParams(-1, 0, 1.0f) : new LinearLayout.LayoutParams(0, -1, 1.0f);
            if (z && i > 0) {
                layoutParams.topMargin = vehicleActivity.n0(8.0f);
            }
            addView(m2, layoutParams);
        }
        a(-1);
    }

    void a(int i) {
        Drawable J1;
        this.b = i;
        boolean z = getOrientation() == 1;
        int i2 = 0;
        while (true) {
            TextView[] textViewArr = this.f33a;
            if (i2 >= textViewArr.length) {
                return;
            }
            boolean z2 = i2 == i;
            textViewArr[i2].setTextColor(z2 ? VehicleActivity.f7 : VehicleActivity.g7);
            this.f33a[i2].setTypeface(z2 ? M0.getBoldTypeface() : M0.getRegularTypeface());
            int i3 = z2 ? (VehicleActivity.m7 & 16777215) | 855638016 : z ? VehicleActivity.s7 : 0;
            TextView textView = this.f33a[i2];
            if (z2 || z) {
                J1 = this.d.J1(i3, z2 ? VehicleActivity.m7 : 0, z ? Math.min(14, M0.j) : 21);
            } else {
                J1 = new ColorDrawable(0);
            }
            textView.setBackgroundDrawable(J1);
            i2++;
        }
    }
}
