package casper.ev.open.vehicle;

import hmgapi.hook.MethodHook;
import java.lang.reflect.Field;

/* renamed from: casper.ev.open.vehicle.h0, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class C0015h0 extends MethodHook {
    final /* synthetic */ int a;

    C0015h0(int i) {
        this.a = i;
    }

    protected void afterHookedMethod(MethodHook.Param param) {
        try {
            Object result = param.getResult();
            if (this.a == 1 && result != null && !C0021k0.g()) {
                try {
                    Field field = result.getClass().getField("mOSDViewUpdate");
                    if (field.getBoolean(result)) {
                        field.setBoolean(result, false);
                    }
                } catch (Throwable unused) {
                }
            }
            int i = this.a;
            if (i == 0) {
                C0021k0.h(result);
            } else {
                C0021k0.i(i, result);
            }
        } catch (Throwable unused2) {
        }
    }
}
