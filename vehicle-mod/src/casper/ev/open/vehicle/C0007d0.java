package casper.ev.open.vehicle;

import android.database.ContentObserver;
import android.os.Handler;

/* renamed from: casper.ev.open.vehicle.d0, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class C0007d0 extends ContentObserver {
    C0007d0(Handler handler) {
        super(handler);
    }

    @Override // android.database.ContentObserver
    public void onChange(boolean z) {
        try {
            C0013g0.a(C0013g0.d.getContentResolver(), C0013g0.f(), false);
        } catch (Throwable unused) {
        }
    }
}
