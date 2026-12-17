package casper.ev.open.vehicle;

import android.content.Intent;
import hmgapi.hook.MethodHook;
import java.lang.reflect.Field;

/* renamed from: casper.ev.open.vehicle.i0, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class C0017i0 extends MethodHook {
    C0017i0() {
    }

    protected void afterHookedMethod(MethodHook.Param param) {
        try {
            Field declaredField = param.thisObject.getClass().getDeclaredField("mModeType");
            declaredField.setAccessible(true);
            Object obj = declaredField.get(param.thisObject);
            String obj2 = obj == null ? "" : obj.toString();
            if (obj2.length() != 0 && !obj2.equals(C0021k0.j) && C0021k0.c != null) {
                C0021k0.j = obj2;
                C0021k0.c.sendBroadcast(new Intent("casper.ev.open.app.DRIVE_MODE").setClassName("casper.ev.open.app", "casper.ev.open.app.NowPlayingReceiver").putExtra("driveMode", obj2));
            }
        } catch (Throwable unused) {
        }
    }
}
