package casper.ev.open.vehicle;

import android.os.Process;
import hmgapi.hook.MethodHook;
import hmgapi.hook.ModContext;
import java.lang.reflect.Method;

/* loaded from: classes.dex */
class M0 extends MethodHook {
    final /* synthetic */ Method a;

    M0(Method method) {
        this.a = method;
    }

    protected void beforeHookedMethod(MethodHook.Param param) {
        try {
            Object[] objArr = param.args;
            if (objArr != null && objArr.length >= 2 && "sys.boot.vbus".equals(objArr[0]) && "on".equals(param.args[1]) && Process.myUid() == 1000 && "adb".equals(this.a.invoke(null, "persist.sys.usb.config"))) {
                param.setResult((Object) null);
                ModContext modContext = Entry.t;
                if (modContext != null) {
                    modContext.log("vehicle: USB ADB on - stock VBUS on at boot skipped");
                }
            }
        } catch (Throwable unused) {
        }
    }
}
