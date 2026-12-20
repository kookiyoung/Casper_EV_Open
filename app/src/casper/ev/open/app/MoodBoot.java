package casper.ev.open.app;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

/* loaded from: classes.dex */
public class MoodBoot extends BroadcastReceiver {
    static void a(Context context, boolean z) {
        try {
            context.getPackageManager().setComponentEnabledSetting(new ComponentName(context, (Class<?>) DashBoot.class), z ? 1 : 2, 1);
        } catch (Throwable unused) {
        }
    }

    static boolean b(Context context) {
        return c(context).getBoolean("dash", false);
    }

    static SharedPreferences c(Context context) {
        return context.getSharedPreferences("boot", 0);
    }

    static void d(Context context, boolean z) {
        c(context).edit().putBoolean("dash", z).apply();
        a(context, z);
    }

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        if (AmbientService.a(context)) {
            AmbientService.b(context);
        }
        if (DrivingLogService.isEnabled(context)) {
            DrivingLogService.start(context);
        }
        if (OverlayDockService.isEnabled(context)) {
            OverlayDockService.start(context);
        }
        try {
            if (HudBridgeService.isEnabled(context)) {
                HudBridgeService.start(context);
            }
        } catch (Throwable ignored) {
        }
        if ("android.intent.action.BOOT_COMPLETED".equals(intent.getAction())) {
            r.v(context);
        }
        if ("android.intent.action.MY_PACKAGE_REPLACED".equals(intent.getAction())) {
            a(context, b(context));
        }
    }
}
