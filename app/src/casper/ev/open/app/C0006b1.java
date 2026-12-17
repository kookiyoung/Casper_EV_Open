package casper.ev.open.app;

import android.content.SharedPreferences;
import android.widget.SeekBar;

/* renamed from: casper.ev.open.app.b1, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class C0006b1 implements SeekBar.OnSeekBarChangeListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ VehicleActivity f102a;

    C0006b1(VehicleActivity vehicleActivity) {
        this.f102a = vehicleActivity;
    }

    @Override // android.widget.SeekBar.OnSeekBarChangeListener
    public void onProgressChanged(SeekBar seekBar, int i, boolean z) {
        int Z = VehicleActivity.Z(i);
        this.f102a.W2.setText(Z == 0 ? "꺼짐" : VehicleActivity.F0(Z));
        if (z) {
            SharedPreferences.Editor edit = AmbientService.h(this.f102a).edit();
            if (Z == 0) {
                edit.putBoolean("cycle", false);
            } else {
                edit.putBoolean("cycle", true).putBoolean("on", false).putInt("cycle_ms", Z);
            }
            edit.apply();
        }
    }

    @Override // android.widget.SeekBar.OnSeekBarChangeListener
    public void onStartTrackingTouch(SeekBar seekBar) {
    }

    @Override // android.widget.SeekBar.OnSeekBarChangeListener
    public void onStopTrackingTouch(SeekBar seekBar) {
        if (!VehicleActivity.A7) {
            AmbientService.b(this.f102a);
        }
        this.f102a.p1();
    }
}
