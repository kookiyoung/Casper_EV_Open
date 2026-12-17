package casper.ev.open.vehicle;

import android.content.Context;
import hmgapi.hook.MethodHook;

/* loaded from: classes.dex */
class Z extends MethodHook {
    final /* synthetic */ Entry a;

    Z(Entry entry) {
        this.a = entry;
    }

    protected void afterHookedMethod(MethodHook.Param param) {
        if (Entry.s) {
            return;
        }
        Entry.s = true;
        Object[] objArr = param.args;
        if (objArr != null && objArr.length > 0) {
            Object obj = objArr[0];
            if (obj instanceof Context) {
                Entry.u = (Context) obj;
            }
        }
        Thread thread = new Thread(new Y(this), "evl-vehicle");
        thread.setDaemon(true);
        thread.start();
    }
}
