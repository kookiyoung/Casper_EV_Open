package casper.ev.open.vehicle;

/* renamed from: casper.ev.open.vehicle.b0, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class RunnableC0003b0 implements Runnable {
    final /* synthetic */ String[] a;
    final /* synthetic */ int b;
    final /* synthetic */ StringBuilder[] c;

    RunnableC0003b0(String[] strArr, int i, StringBuilder[] sbArr) {
        this.a = strArr;
        this.b = i;
        this.c = sbArr;
    }

    @Override // java.lang.Runnable
    public void run() {
        android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND);
        String[] strArr = this.a;
        int i = this.b;
        String str = strArr[i];
        if (str != null) {
            Entry.g(this.c[i], str);
        } else {
            Entry.d(this.c[i]);
        }
    }
}
