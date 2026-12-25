package casper.ev.open.vehicle;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;
import hmgapi.hook.MethodHook;
import hmgapi.hook.ModContext;
import java.lang.reflect.Method;

/* loaded from: classes.dex */
class Q0 extends MethodHook {
    final /* synthetic */ Method a;
    final /* synthetic */ Method b;
    final /* synthetic */ Method c;
    final /* synthetic */ Context d;

    Q0(Method method, Method method2, Method method3, Context context) {
        this.a = method;
        this.b = method2;
        this.c = method3;
        this.d = context;
    }

    /* JADX WARN: Removed duplicated region for block: B:19:0x0075  */
    /* JADX WARN: Removed duplicated region for block: B:21:0x0076 A[Catch: all -> 0x004e, TryCatch #0 {all -> 0x004e, blocks: (B:2:0x0000, B:7:0x0010, B:11:0x0019, B:14:0x0041, B:17:0x0064, B:21:0x0076, B:23:0x00ba, B:27:0x0051, B:30:0x005a), top: B:1:0x0000 }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    protected void beforeHookedMethod(MethodHook.Param param) {
        Object obj;
        try {
            if (!"0".equals(C0022l.b("persist.sys.evl.vrcs")) && (obj = param.args[0]) != null) {
                int cmdId = ((Integer) this.a.invoke(obj, (Object[]) null)).intValue();
                String disp = (String) this.b.invoke(obj, (Object[]) null);
                String rawRec = (String) this.c.invoke(obj, (Object[]) null);
                String rec = R0.b(rawRec);
                boolean matched = false;
                if (cmdId == 221000) {
                    if ((disp != null && disp.trim().equalsIgnoreCase("CBS")) || R0.e.contains(rec)) {
                        matched = true;
                    }
                }
                if (!matched && !R0.d.contains(rec)) {
                    VoiceClimate.Cmd vc = VoiceClimate.match(rawRec != null && rawRec.length() > 0 ? rawRec : disp);
                    if (vc == null && disp != null && disp.length() > 0) {
                        vc = VoiceClimate.match(disp);
                    }
                    if (vc == null) {
                        return;
                    }
                    param.setResult((Object) null);
                    long nowVc = SystemClock.elapsedRealtime();
                    if (nowVc - VoiceClimate.lastClimateAt < 1200L) {
                        return;
                    }
                    VoiceClimate.lastClimateAt = nowVc;
                    VoiceClimate.execute(this.d.getApplicationContext(), vc, true);
                    ModContext vcLog = Entry.t;
                    if (vcLog != null) {
                        vcLog.log("vehicle: voice climate \"" + vc.label + "\" (heard: " + rawRec + ")");
                    }
                    return;
                }
                param.setResult((Object) null);
                long now = SystemClock.elapsedRealtime();
                if (now - R0.f < 3000L) {
                    return;
                }
                R0.f = now;
                Intent intent = new Intent();
                intent.setComponent(new ComponentName("casper.ev.open.app", "casper.ev.open.app.VehicleActivity"));
                intent.addFlags(335544320);
                this.d.getApplicationContext().sendBroadcast(
                    new Intent("com.hkmc.intent.action.TOAST")
                        .putExtra("com.hkmc.intent.extra.TOAST_MESSAGE", "Casper EV Open 실행")
                        .putExtra("com.hkmc.intent.extra.TOAST_POPUPSHOWING", true)
                );
                this.d.getApplicationContext().startActivity(intent);
                ModContext modContext = Entry.t;
                if (modContext != null) {
                    modContext.log("vehicle: voice \"CS\" (heard as " + disp + " / " + this.c.invoke(obj, (Object[]) null) + ") -> EV-Link launcher, radio skipped");
                }
            }
        } catch (Throwable th) {
            ModContext modContext2 = Entry.t;
            if (modContext2 != null) {
                modContext2.error("vehicle: voice CS", th);
            }
        }
    }
}
