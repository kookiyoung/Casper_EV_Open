package casper.ev.open.vehicle;

import hmgapi.hook.MethodHook;
import hmgapi.hook.ModContext;
import java.lang.reflect.Field;

/* renamed from: casper.ev.open.vehicle.k, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class C0020k extends MethodHook {
    final /* synthetic */ Field a;

    C0020k(Field field) {
        this.a = field;
    }

    protected void afterHookedMethod(MethodHook.Param param) {
        String str;
        boolean c = C0022l.c();
        if (c) {
            try {
                this.a.setBoolean(param.thisObject, false);
            } catch (Throwable unused) {
            }
        }
        if (c != C0022l.g) {
            C0022l.g = c;
            ModContext modContext = Entry.t;
            if (modContext != null) {
                StringBuilder sb = new StringBuilder();
                sb.append("vehicle: Bluetooth auto transform ");
                if (c) {
                    StringBuilder sb2 = new StringBuilder();
                    sb2.append("off (");
                    sb2.append(C0022l.g() ? "Android Auto / CarPlay connected" : C0022l.j() ? "USB projection on the port" : "waiting for the USB projection after boot");
                    sb2.append(")");
                    str = sb2.toString();
                } else {
                    str = "back to the stock setting";
                }
                sb.append(str);
                modContext.log(sb.toString());
            }
        }
    }
}
