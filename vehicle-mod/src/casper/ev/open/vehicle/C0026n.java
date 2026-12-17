package casper.ev.open.vehicle;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import hmgapi.hook.MethodHook;
import hmgapi.hook.ModContext;
import java.lang.reflect.Method;
import java.util.Set;

/* renamed from: casper.ev.open.vehicle.n, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class C0026n extends MethodHook {
    C0026n() {
    }

    protected void beforeHookedMethod(MethodHook.Param param) {
        ModContext modContext;
        Object[] objArr = param.args;
        if (objArr == null || objArr.length < 3) {
            return;
        }
        Object obj = objArr[1];
        if ((obj instanceof Context) && (objArr[2] instanceof Integer)) {
            Context context = (Context) obj;
            Object obj2 = objArr[0];
            String str = obj2 instanceof String ? (String) obj2 : null;
            try {
                String resourceEntryName = context.getResources().getResourceEntryName(((Integer) param.args[2]).intValue());
                if (C0028o.i) {
                    return;
                }
                Set<String> set = C0028o.b;
                if (set.contains(resourceEntryName)) {
                    C0028o.h = SystemClock.elapsedRealtime();
                }
                if (!set.contains(resourceEntryName) && (modContext = Entry.t) != null) {
                    modContext.log("vehicle: Bluetooth notice " + resourceEntryName);
                }
                if (C0028o.e.matcher(resourceEntryName).matches()) {
                    if (SystemClock.elapsedRealtime() >= 240000 || !C0028o.d()) {
                        return;
                    }
                    param.setResult((Object) null);
                    new Handler(Looper.getMainLooper()).postDelayed(new RunnableC0024m(this, SystemClock.elapsedRealtime(), (Method) param.method, param.thisObject, (Object[]) param.args.clone()), 45000L);
                    ModContext modContext2 = Entry.t;
                    if (modContext2 != null) {
                        modContext2.log("vehicle: Bluetooth error notice held while the phone is asked again: " + resourceEntryName);
                        return;
                    }
                    return;
                }
                if (set.contains(resourceEntryName)) {
                    boolean g = C0022l.g();
                    if (g) {
                        C0028o.c(context, str);
                    } else if (!C0028o.d() || !C0028o.b(context, str)) {
                        return;
                    }
                    param.setResult((Object) null);
                    ModContext modContext3 = Entry.t;
                    if (modContext3 != null) {
                        StringBuilder sb = new StringBuilder();
                        sb.append("vehicle: Bluetooth connected notice skipped (");
                        sb.append(g ? "Android Auto / CarPlay connected" : "phone used for Android Auto / CarPlay");
                        sb.append("): ");
                        sb.append(resourceEntryName);
                        modContext3.log(sb.toString());
                    }
                }
            } catch (Throwable unused) {
            }
        }
    }
}
