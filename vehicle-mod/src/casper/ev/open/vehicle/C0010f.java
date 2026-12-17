package casper.ev.open.vehicle;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import hmgapi.hook.ModContext;
import java.lang.reflect.Method;

/* renamed from: casper.ev.open.vehicle.f, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class C0010f extends BroadcastReceiver {
    final /* synthetic */ Method a;

    C0010f(Method method) {
        this.a = method;
    }

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        int intExtra = intent.getIntExtra("code", -1);
        Object obj = C0012g.c;
        if (C0012g.a(intExtra)) {
            if (obj == null) {
                ModContext modContext = Entry.t;
                if (modContext != null) {
                    modContext.log("vehicle: AA key " + intExtra + ": no session");
                    return;
                }
                return;
            }
            try {
                this.a.invoke(obj, Integer.valueOf(intExtra), 0, 0);
                this.a.invoke(obj, Integer.valueOf(intExtra), 1, 0);
            } catch (Throwable th) {
                ModContext modContext2 = Entry.t;
                if (modContext2 != null) {
                    modContext2.error("vehicle: AA key", th);
                }
            }
        }
    }
}
