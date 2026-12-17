package casper.ev.open.vehicle;

/* loaded from: classes.dex */
final class H0 {
    static final long d = 2000;
    static final int e = Integer.MIN_VALUE;
    int a;
    int b = e;
    long c;

    H0(int i) {
        this.a = i;
    }

    synchronized void a(int i, long j) {
        this.b = i;
        this.c = j;
    }

    synchronized int b(long j) {
        int i = this.b;
        if (i != e && j - this.c >= d) {
            this.b = e;
            if (i == this.a) {
                return e;
            }
            this.a = i;
            return i;
        }
        return e;
    }
}
