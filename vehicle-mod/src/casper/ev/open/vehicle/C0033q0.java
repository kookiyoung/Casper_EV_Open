package casper.ev.open.vehicle;

import android.content.Context;
import android.content.Intent;
import hmgapi.hook.MethodHook;
import java.lang.reflect.Method;

/* renamed from: casper.ev.open.vehicle.q0, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class C0033q0 extends MethodHook {
    final /* synthetic */ Method a;
    final /* synthetic */ Context b;

    C0033q0(Method method, Context context) {
        this.a = method;
        this.b = context;
    }

    protected void beforeHookedMethod(MethodHook.Param param) {
        String str;
        try {
            if (!t0.c && !"0".equals(C0022l.b("persist.sys.evl.ppswitch"))) {
                Object[] objArr = param.args;
                int length = objArr.length;
                int i = 0;
                while (true) {
                    if (i >= length) {
                        str = null;
                        break;
                    }
                    Object obj = objArr[i];
                    if ((obj instanceof String) && ((String) obj).matches("([0-9A-Fa-f]{2}:){5}[0-9A-Fa-f]{2}")) {
                        str = (String) obj;
                        break;
                    }
                    i++;
                }
                if (!"1".equals(C0022l.b("sys.evl.cp"))) {
                    t0.a(param, this.a, str);
                    return;
                }
                String b = C0022l.b("sys.evl.cpaddr");
                if ((str == null || b == null || !str.equalsIgnoreCase(b)) && t0.f(this.b, str)) {
                    if (t0.d) {
                        param.setResult((Object) null);
                        return;
                    }
                    t0.d = true;
                    param.setResult((Object) null);
                    Object obj2 = param.thisObject;
                    Object[] objArr2 = (Object[]) param.args.clone();
                    this.b.getApplicationContext().sendBroadcast(new Intent("cs.evlink.cpwl.CP_SWITCH").putExtra("to", String.valueOf(str)));
                    t0.d("vehicle: phone switch to " + str + ": CarPlay asked to end first");
                    new Thread(new RunnableC0031p0(this, obj2, objArr2, str), "evl-pp-switch").start();
                }
            }
        } catch (Throwable th) {
            t0.d("vehicle: phone switch hook " + th);
        }
    }
}
