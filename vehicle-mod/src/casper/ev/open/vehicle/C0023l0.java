package casper.ev.open.vehicle;

import android.content.Context;
import android.content.Intent;
import hmgapi.hook.MethodHook;
import hmgapi.hook.ModContext;

/* renamed from: casper.ev.open.vehicle.l0, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class C0023l0 extends MethodHook {
    C0023l0() {
    }

    protected void beforeHookedMethod(MethodHook.Param param) {
        Object[] objArr = param.args;
        if (objArr == null || objArr.length < 1) {
            return;
        }
        Object obj = objArr[0];
        if (obj instanceof Intent) {
            Intent intent = (Intent) obj;
            if ("android.bluetooth.pbap.dialog.action.LAUNCH".equals(intent.getAction())) {
                try {
                    if (intent.resolveActivity(((Context) param.thisObject).getPackageManager()) != null) {
                        return;
                    }
                    param.setResult((Object) null);
                    ModContext modContext = Entry.t;
                    if (modContext != null) {
                        modContext.log("vehicle: phonebook popup start skipped (popup turned off), Bluetooth app kept running");
                    }
                } catch (Throwable unused) {
                }
            }
        }
    }
}
