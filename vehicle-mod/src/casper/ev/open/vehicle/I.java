package casper.ev.open.vehicle;

import android.content.Intent;

/* loaded from: classes.dex */
class I implements Runnable {
    I() {
    }

    @Override // java.lang.Runnable
    public void run() {
        try {
            J.f.startActivity(new Intent().setClassName("com.daudio.app.dipo", "com.daudio.app.dipo.ui.DipoActivity").addFlags(268435456));
            J.d("vehicle: CarPlay screen shown after the restart");
        } catch (Throwable th) {
            J.d("vehicle: CarPlay screen " + th);
        }
    }
}
