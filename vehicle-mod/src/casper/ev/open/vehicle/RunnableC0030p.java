package casper.ev.open.vehicle;

/* renamed from: casper.ev.open.vehicle.p, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class RunnableC0030p implements Runnable {
    RunnableC0030p() {
    }

    @Override // java.lang.Runnable
    public void run() {
        while (true) {
            try {
                Thread.sleep(30000L);
                C0032q.a();
            } catch (Throwable unused) {
            }
        }
    }
}
