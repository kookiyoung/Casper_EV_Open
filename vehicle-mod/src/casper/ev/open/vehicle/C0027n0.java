package casper.ev.open.vehicle;

import android.os.SystemClock;
import hmgapi.hook.MethodHook;

/* renamed from: casper.ev.open.vehicle.n0, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class C0027n0 extends MethodHook {
    C0027n0() {
    }

    /* JADX WARN: Removed duplicated region for block: B:22:0x0055 A[Catch: all -> 0x004d, TryCatch #0 {all -> 0x004d, blocks: (B:3:0x0002, B:8:0x000f, B:12:0x0017, B:16:0x0030, B:18:0x0046, B:22:0x0055, B:24:0x005f, B:28:0x006b, B:26:0x0070, B:32:0x0076, B:36:0x007d, B:41:0x004f), top: B:2:0x0002 }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    protected void beforeHookedMethod(MethodHook.Param param) {
        Object obj;
        try {
            if (SystemClock.elapsedRealtime() <= 180000L && (obj = param.args[0]) != null) {
                Class<?> cls = obj.getClass();
                if (Boolean.TRUE.equals(cls.getMethod("getWLDAutoConnection", (Class<?>[]) null).invoke(obj, (Object[]) null))) {
                    return;
                }
                String addr = (String) cls.getMethod("getWLDevBtAddr", (Class<?>[]) null).invoke(obj, (Object[]) null);
                String order = C0022l.b("sys.evl.order");
                if (order == null || order.length() < 17) {
                    order = t0.e();
                }
                String first = null;
                if (order != null) {
                    for (String part : order.split(";")) {
                        if (part.trim().length() >= 17) {
                            first = part.trim();
                            break;
                        }
                    }
                }
                if (addr != null && first != null && addr.equalsIgnoreCase(first)) {
                    cls.getMethod("setWLDAutoConnection", Boolean.TYPE).invoke(obj, Boolean.TRUE);
                    t0.d("vehicle: start-up: " + addr + " is first in the device list, its Android Auto connects (stock auto flag was off)");
                }
            }
        } catch (Throwable th) {
            t0.d("vehicle: start-up auto flag " + th);
        }
    }
}
