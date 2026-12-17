package casper.ev.open.app;

import android.app.ActivityManager;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.bluetooth.BluetoothAdapter;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;
import java.lang.reflect.Method;
import java.util.List;

/* loaded from: classes.dex */
public class DashBoot extends BroadcastReceiver {

    /* renamed from: a, reason: collision with root package name */
    static final String[] f17a = {"com.google.android.projection.sink", "com.daudio.app.dipo"};

    static void a(Context context, long j, boolean z) {
        ((AlarmManager) context.getSystemService("alarm")).set(3, j, PendingIntent.getBroadcast(context, 0, new Intent(context, (Class<?>) DashBoot.class).setAction("casper.ev.open.app.BOOT_DASH").putExtra("late", z), 134217728));
    }

    static boolean b() {
        try {
            BluetoothAdapter defaultAdapter = BluetoothAdapter.getDefaultAdapter();
            if (defaultAdapter != null && defaultAdapter.isEnabled()) {
                if (defaultAdapter.getProfileConnectionState(1) != 2) {
                    if (defaultAdapter.getProfileConnectionState(2) != 2) {
                        return false;
                    }
                }
                return true;
            }
        } catch (Throwable unused) {
        }
        return false;
    }

    static boolean c() {
        try {
            Method method = Class.forName("android.os.SystemProperties").getMethod("get", String.class, String.class);
            if (!"1".equals(method.invoke(null, "sys.evl.aa", ""))) {
                if (!"1".equals(method.invoke(null, "sys.evl.cp", ""))) {
                    return false;
                }
            }
            return true;
        } catch (Throwable unused) {
            return false;
        }
    }

    static boolean d(Context context) {
        ComponentName componentName;
        ComponentName componentName2;
        try {
            List<ActivityManager.RunningTaskInfo> runningTasks = ((ActivityManager) context.getSystemService("activity")).getRunningTasks(1);
            if (runningTasks != null && !runningTasks.isEmpty()) {
                componentName = runningTasks.get(0).topActivity;
                if (componentName != null) {
                    componentName2 = runningTasks.get(0).topActivity;
                    String packageName = componentName2.getPackageName();
                    for (String str : f17a) {
                        if (str.equals(packageName)) {
                            return true;
                        }
                    }
                }
            }
        } catch (Throwable unused) {
        }
        return false;
    }

    static boolean e() {
        try {
            return "t".equals(Class.forName("android.os.SystemProperties").getMethod("get", String.class, String.class).invoke(null, "persist.sys.iap2.wifi", ""));
        } catch (Throwable unused) {
            return false;
        }
    }

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        if (MoodBoot.b(context)) {
            if (!"casper.ev.open.app.BOOT_DASH".equals(intent.getAction())) {
                if ("android.intent.action.BOOT_COMPLETED".equals(intent.getAction())) {
                    a(context, Math.max(SystemClock.elapsedRealtime() + 3000, 50000L), false);
                }
            } else {
                if (c() || d(context)) {
                    return;
                }
                if (!intent.getBooleanExtra("late", false) && e() && b()) {
                    a(context, 150000L, true);
                } else {
                    context.startActivity(new Intent(context, (Class<?>) VehicleActivity.class).addFlags(268435456));
                }
            }
        }
    }
}
