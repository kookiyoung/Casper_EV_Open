package casper.ev.open.vehicle;

import android.app.Dialog;
import android.os.Handler;
import android.os.Looper;
import hmgapi.hook.MethodHook;

/* loaded from: classes.dex */
class T extends MethodHook {
    T() {
    }

    protected void afterHookedMethod(MethodHook.Param param) {
        new Handler(Looper.getMainLooper()).postDelayed(new S(this, (Dialog) param.thisObject), 300L);
    }
}
