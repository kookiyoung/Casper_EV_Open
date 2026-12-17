package casper.ev.open.vehicle;

/* renamed from: casper.ev.open.vehicle.z, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class RunnableC0042z implements Runnable {
    final /* synthetic */ int a;
    final /* synthetic */ int b;

    RunnableC0042z(int i, int i2) {
        this.a = i;
        this.b = i2;
    }

    @Override // java.lang.Runnable
    public void run() {
        try {
            if (A.f == this.a && A.c != 1 && A.d == 0 && A.e == 0) {
                Q.f("Play");
                Q.c("vehicle: CarPlay music put back after the reconnect (" + this.b + "/2)");
            }
        } catch (Throwable th) {
            Q.c("vehicle: CarPlay music after reconnect failed " + th);
        }
    }
}
