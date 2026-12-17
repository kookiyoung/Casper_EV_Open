package casper.ev.open.app;

/* loaded from: classes.dex */
class P1 implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ Q1 f61a;

    P1(Q1 q1) {
        this.f61a = q1;
    }

    @Override // java.lang.Runnable
    public void run() {
        int[] iArr = new int[9];
        if (VehicleActivity.A7) {
            System.arraycopy(new int[]{200, 200, 1, 1, 2, 1, 1, 2, 1}, 0, iArr, 0, 9);
        } else {
            int[] iArr2 = {35, 34, 61, 94, 109, 80};
            for (int i = 0; i < 6; i++) {
                iArr[i] = AbstractC0024g.c("com.hkmc.micom.hev", "com.hkmc.hev.IHEVService", 3, Integer.valueOf(iArr2[i]), true, -1);
            }
            iArr[6] = AbstractC0024g.c("com.hkmc.micom.usm", "com.hkmc.usm.IUSMService", 519, null, true, -1);
            iArr[7] = AbstractC0024g.c("com.hkmc.micom.usm", "com.hkmc.usm.IUSMService", 522, null, true, -1);
        }
        this.f61a.f65a.f84a.post(new O1(this, iArr));
    }
}
