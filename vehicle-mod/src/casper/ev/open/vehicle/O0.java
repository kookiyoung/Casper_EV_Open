package casper.ev.open.vehicle;

import hmgapi.hook.MethodHook;

/* loaded from: classes.dex */
class O0 extends MethodHook {
    O0() {
    }

    protected void beforeHookedMethod(MethodHook.Param param) {
        if ("0".equals(C0022l.b("persist.sys.evl.vrcs"))) {
            return;
        }
        Object obj = param.args[0];
        if (obj instanceof String) {
            String str = (String) obj;
            String replaceAll = R0.g.matcher(str).replaceAll("$1CS$2");
            if (replaceAll.equals(str)) {
                return;
            }
            param.args[0] = replaceAll;
        }
    }
}
