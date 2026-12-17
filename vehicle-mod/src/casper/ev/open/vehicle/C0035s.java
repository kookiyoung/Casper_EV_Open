package casper.ev.open.vehicle;

import android.bluetooth.BluetoothDevice;
import android.os.SystemClock;
import hmgapi.hook.MethodHook;
import java.lang.reflect.Method;

/* renamed from: casper.ev.open.vehicle.s, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class C0035s extends MethodHook {
    final /* synthetic */ Method a;

    C0035s(Method method) {
        this.a = method;
    }

    protected void beforeHookedMethod(MethodHook.Param param) {
        try {
            if (SystemClock.elapsedRealtime() >= Long.parseLong(C0022l.b("sys.evl.cphold"))) {
                return;
            }
            String str = null;
            Object invoke = this.a.invoke(param.thisObject, null);
            if (invoke != null) {
                str = invoke instanceof BluetoothDevice ? ((BluetoothDevice) invoke).getAddress() : String.valueOf(invoke);
            }
            String b = C0022l.b("persist.sys.evl.cpphone");
            if (str != null) {
                if (b == null || !str.equalsIgnoreCase(b)) {
                    param.setResult(Boolean.FALSE);
                    C0038v.c("vehicle: phone switch: stock cancel of " + str + "'s Bluetooth connection refused (iPhone held back)");
                }
            }
        } catch (Throwable unused) {
        }
    }
}
