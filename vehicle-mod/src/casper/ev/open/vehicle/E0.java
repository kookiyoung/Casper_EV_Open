package casper.ev.open.vehicle;

/* loaded from: classes.dex */
class E0 implements Runnable {
    final /* synthetic */ F0 a;

    E0(F0 f0) {
        this.a = f0;
    }

    @Override // java.lang.Runnable
    public void run() {
        if (G0.e) {
            G0.e = false;
            Entry.t.log("vehicle: AA reconnect - not connected in 20 s");
        }
    }
}
