package casper.ev.open.vehicle;

/* loaded from: classes.dex */
class K0 implements Runnable {
    K0() {
    }

    @Override // java.lang.Runnable
    public void run() {
        while (true) {
            try {
                L0.l();
            } catch (Throwable unused) {
            }
            try {
                Thread.sleep(30000L);
            } catch (InterruptedException unused2) {
                return;
            }
        }
    }
}
