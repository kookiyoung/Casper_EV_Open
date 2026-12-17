package casper.ev.open.vehicle;

import hmgapi.hook.ModContext;
import java.lang.reflect.Method;

/* renamed from: casper.ev.open.vehicle.m, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class RunnableC0024m implements Runnable {
    final /* synthetic */ long a;
    final /* synthetic */ Method b;
    final /* synthetic */ Object c;
    final /* synthetic */ Object[] d;
    final /* synthetic */ C0026n e;

    RunnableC0024m(C0026n c0026n, long j, Method method, Object obj, Object[] objArr) {
        this.e = c0026n;
        this.a = j;
        this.b = method;
        this.c = obj;
        this.d = objArr;
    }

    @Override // java.lang.Runnable
    public void run() {
        if (C0028o.h > this.a) {
            ModContext modContext = Entry.t;
            if (modContext != null) {
                modContext.log("vehicle: Bluetooth error notice dropped (phone connected on retry)");
                return;
            }
            return;
        }
        try {
            C0028o.i = true;
            this.b.setAccessible(true);
            this.b.invoke(this.c, this.d);
        } catch (Throwable th) {
            try {
                ModContext modContext2 = Entry.t;
                if (modContext2 != null) {
                    modContext2.error("vehicle: Bluetooth error notice", th);
                }
            } finally {
                C0028o.i = false;
            }
        }
    }
}
