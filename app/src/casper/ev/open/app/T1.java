package casper.ev.open.app;

/* loaded from: classes.dex */
class T1 implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ int[][] f77a;
    final /* synthetic */ int b;
    final /* synthetic */ int c;
    final /* synthetic */ VehicleActivity d;

    T1(VehicleActivity vehicleActivity, int[][] iArr, int i, int i2) {
        this.d = vehicleActivity;
        this.f77a = iArr;
        this.b = i;
        this.c = i2;
    }

    @Override // java.lang.Runnable
    public void run() {
        for (int[] iArr : this.f77a) {
            if (iArr != null) {
                int i = iArr[0];
                if (i == 28) {
                    AbstractC0024g.e("com.hkmc.micom.datc", "com.hkmc.datc.IDATCService", 65, 28, iArr[1]);
                } else {
                    VehicleActivity.W(this.b, this.c, i, iArr[1]);
                }
                try {
                    Thread.sleep(700L);
                } catch (InterruptedException unused) {
                }
            }
        }
        this.d.f84a.post(new S1(this));
    }
}
