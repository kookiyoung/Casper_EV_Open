package casper.ev.open.vehicle;

/* renamed from: casper.ev.open.vehicle.e0, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class RunnableC0009e0 implements Runnable {
    RunnableC0009e0() {
    }

    @Override // java.lang.Runnable
    public void run() {
        boolean f = C0013g0.f();
        try {
            C0013g0.a(C0013g0.d.getContentResolver(), f, true);
        } catch (Throwable th) {
            Entry.t.error("vehicle: full screen keys", th);
        }
        C0013g0.b(C0013g0.d, f, 15);
    }
}
