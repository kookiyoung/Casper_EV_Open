package casper.ev.open.app;

import android.content.SharedPreferences;

/* renamed from: casper.ev.open.app.h, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class RunnableC0028h implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ ChargeService f124a;

    RunnableC0028h(ChargeService chargeService) {
        this.f124a = chargeService;
    }

    @Override // java.lang.Runnable
    public void run() {
        if (!AbstractC0024g.i()) {
            this.f124a.b();
            return;
        }
        SharedPreferences d = ChargeService.d(this.f124a);
        int i = -1;
        int i2 = d.getInt("sml_level", -1);
        boolean z = System.currentTimeMillis() - d.getLong("sml_level_t", 0L) < 4500;
        if (i2 > 0 && z && !d.contains("amb_saved")) {
            int i3 = AmbientService.h(this.f124a).getInt("base", -1);
            if (i3 > 1) {
                i = i3;
            } else if (i2 > 1) {
                i = i2;
            }
            if (i > 0) {
                d.edit().putInt("amb_saved", i).apply();
            }
            if (i2 > 1) {
                AbstractC0024g.o(1);
            }
        }
        AbstractC0024g.l();
        this.f124a.b = System.currentTimeMillis();
        this.f124a.h();
    }
}
