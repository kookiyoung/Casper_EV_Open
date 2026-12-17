package casper.ev.open.vehicle;

/* renamed from: casper.ev.open.vehicle.o0, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class RunnableC0029o0 implements Runnable {
    final /* synthetic */ Object[] a;
    final /* synthetic */ Object b;
    final /* synthetic */ boolean[] c;
    final /* synthetic */ RunnableC0031p0 d;

    RunnableC0029o0(RunnableC0031p0 runnableC0031p0, Object[] objArr, Object obj, boolean[] zArr) {
        this.d = runnableC0031p0;
        this.a = objArr;
        this.b = obj;
        this.c = zArr;
    }

    @Override // java.lang.Runnable
    public void run() {
        t0.c = true;
        try {
            this.d.d.a.setAccessible(true);
            RunnableC0031p0 runnableC0031p0 = this.d;
            runnableC0031p0.d.a.invoke(runnableC0031p0.a, runnableC0031p0.b);
            t0.c = false;
            synchronized (this.b) {
                this.c[0] = true;
                this.b.notifyAll();
            }
        } catch (Throwable th) {
            try {
                this.a[0] = th;
                t0.c = false;
                synchronized (this.b) {
                    this.c[0] = true;
                    this.b.notifyAll();
                }
            } catch (Throwable th2) {
                t0.c = false;
                synchronized (this.b) {
                    this.c[0] = true;
                    this.b.notifyAll();
                    throw th2;
                }
            }
        }
    }
}
