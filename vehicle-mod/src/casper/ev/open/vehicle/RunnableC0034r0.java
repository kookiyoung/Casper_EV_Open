package casper.ev.open.vehicle;

/* renamed from: casper.ev.open.vehicle.r0, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class RunnableC0034r0 implements Runnable {
    final /* synthetic */ s0 a;

    RunnableC0034r0(s0 s0Var) {
        this.a = s0Var;
    }

    @Override // java.lang.Runnable
    public void run() {
        t0.c = true;
        try {
            this.a.b.setAccessible(true);
            s0 s0Var = this.a;
            s0Var.b.invoke(s0Var.c, s0Var.d);
        } catch (Throwable th) {
            try {
                t0.d("vehicle: start-up replay " + th);
            } finally {
                t0.c = false;
            }
        }
    }
}
