package casper.ev.open.vehicle;

import android.content.Context;
import android.content.Intent;
import android.os.Parcel;

/* renamed from: casper.ev.open.vehicle.i, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class RunnableC0016i implements Runnable {
    final /* synthetic */ Context a;
    final /* synthetic */ String b;
    final /* synthetic */ boolean c;
    final /* synthetic */ String d;
    final /* synthetic */ int e;
    final /* synthetic */ String f;

    RunnableC0016i(Context context, String str, boolean z, String str2, int i, String str3) {
        this.a = context;
        this.b = str;
        this.c = z;
        this.d = str2;
        this.e = i;
        this.f = str3;
    }

    /* JADX WARN: Code restructure failed: missing block: B:37:0x0030, code lost:
    
        if (casper.ev.open.vehicle.C0018j.c(r1) != false) goto L19;
     */
    @Override // java.lang.Runnable
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public void run() {
        try {
            if (!C0018j.g()) {
                return;
            }
            String a = C0018j.a(this.a);
            if (this.b.equals(a)) {
                return;
            }
            if (!((this.c || this.e == 116) && "com.android.btsettings".equals(a))) {
                if (!C0018j.c(a)) {
                    C0018j.b("vehicle: " + this.d + " at start-up - front screen kept (" + a + ")");
                    return;
                }
            }
            if (C0018j.e()) {
                C0018j.b("vehicle: " + this.d + " at start-up - front screen kept (" + a + ")");
                return;
            }
            Parcel obtain = Parcel.obtain();
            Parcel obtain2 = Parcel.obtain();
            try {
                obtain.writeInt(this.e);
                obtain.writeInt(0);
                obtain.writeString("casper.ev.open.app");
                obtain.writeString("casper.ev.open.app.focus");
                C0018j.d().transact(1, obtain, obtain2, 0);
                obtain.recycle();
                obtain2.recycle();
                this.a.startActivity(new Intent().setClassName(this.b, this.f).addFlags(268435456));
                C0018j.b("vehicle: " + this.d + (this.c ? " picked in Device connections" : (this.e == 116 ? " connected/reconnected" : " at start-up")) + " - shown at once (front was " + a + ")");
            } catch (Throwable th) {
                obtain.recycle();
                obtain2.recycle();
                throw th;
            }
        } catch (Throwable th2) {
            C0018j.b("vehicle: " + this.d + " start-up screen " + th2);
        }
    }
}
