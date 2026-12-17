package casper.ev.open.app;

import android.content.SharedPreferences;

/* renamed from: casper.ev.open.app.r1, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class RunnableC0069r1 implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ int f165a;
    final /* synthetic */ boolean b;
    final /* synthetic */ SharedPreferences c;
    final /* synthetic */ VehicleActivity d;

    RunnableC0069r1(VehicleActivity vehicleActivity, int i, boolean z, SharedPreferences sharedPreferences) {
        this.d = vehicleActivity;
        this.f165a = i;
        this.b = z;
        this.c = sharedPreferences;
    }

    @Override // java.lang.Runnable
    public void run() {
        if (this.f165a == 1) {
            if (!this.b) {
                AbstractC0024g.k(this.c.getInt("n_opt", 1));
                return;
            } else {
                this.c.edit().putInt("n_opt", AbstractC0024g.b()).apply();
                AbstractC0024g.f();
                return;
            }
        }
        SharedPreferences h = AmbientService.h(this.d);
        int i = 10;
        if (!this.b) {
            int i2 = this.c.getInt("n_alv", 10);
            AbstractC0024g.o(i2);
            ChargeService.a(this.d, i2);
            h.edit().putBoolean("on", this.c.getBoolean("n_aon", false)).putBoolean("cycle", this.c.getBoolean("n_acy", false)).apply();
            AmbientService.b(this.d);
            return;
        }
        boolean z = h.getBoolean("on", false);
        boolean z2 = h.getBoolean("cycle", false);
        int i3 = h.getInt("base", -1);
        int i4 = ChargeService.d(this.d).getInt("sml_level", -1);
        if (i3 > 1) {
            i = i3;
        } else if (i4 > 1) {
            i = i4;
        }
        this.c.edit().putBoolean("n_aon", z).putBoolean("n_acy", z2).putInt("n_alv", i).apply();
        h.edit().putBoolean("on", false).putBoolean("cycle", false).apply();
        AmbientService.b(this.d);
        try {
            Thread.sleep(1500L);
        } catch (InterruptedException unused) {
        }
        AbstractC0024g.o(1);
    }
}
