package casper.ev.open.vehicle;

/* loaded from: classes.dex */
class D0 implements Runnable {
    D0() {
    }

    @Override // java.lang.Runnable
    public void run() {
        if (G0.d != null) {
            Entry.t.log("vehicle: AA reconnect - no disconnect seen in 10 s");
            G0.d = null;
        }
    }
}
