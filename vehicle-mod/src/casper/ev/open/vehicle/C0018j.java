package casper.ev.open.vehicle;

import android.app.ActivityManager;
import android.content.ComponentName;
import android.content.Context;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Parcel;
import android.os.SystemClock;
import hmgapi.hook.ModContext;
import java.io.BufferedReader;
import java.io.FileReader;
import java.util.List;

/* renamed from: casper.ev.open.vehicle.j, reason: case insensitive filesystem */
/* loaded from: classes.dex */
final class C0018j {
    static final long a = 300000;
    static final String b = "/data/data/casper.ev.open.app/files/focus.conf";
    static boolean c;
    static volatile long lastAaOpenAt = 0L;

    private C0018j() {
    }

    static String a(Context context) {
        ComponentName componentName;
        ComponentName componentName2;
        try {
            List<ActivityManager.RunningTaskInfo> runningTasks = ((ActivityManager) context.getSystemService("activity")).getRunningTasks(1);
            if (runningTasks == null || runningTasks.isEmpty()) {
                return "";
            }
            componentName = runningTasks.get(0).topActivity;
            if (componentName == null) {
                return "";
            }
            componentName2 = runningTasks.get(0).topActivity;
            return componentName2.getPackageName();
        } catch (Throwable unused) {
            return null;
        }
    }

    static void b(String str) {
        try {
            ModContext modContext = Entry.t;
            if (modContext != null) {
                modContext.log(str);
            }
        } catch (Throwable unused) {
        }
    }

    static boolean c(String str) {
        if (str != null) {
            return str.length() == 0 || str.equals("com.android.launcher3") || str.equals("com.mnsoft.navi") || str.startsWith("com.hkmc.av.") || str.startsWith("com.daudio.av.") || str.equals("casper.ev.open.app");
        }
        return false;
    }

    static IBinder d() throws Exception {
        return (IBinder) Class.forName("android.os.ServiceManager").getMethod("getService", String.class).invoke(null, "com.hkmc.micom.mode");
    }

    static boolean e() {
        Parcel obtain = Parcel.obtain();
        Parcel obtain2 = Parcel.obtain();
        boolean z = false;
        try {
            d().transact(29, obtain, obtain2, 0);
            obtain2.readException();
            if (obtain2.readInt() == 1) {
                z = true;
            }
        } catch (Throwable unused) {
        }
        obtain.recycle();
        obtain2.recycle();
        return z;
    }

    static void f(Context context, int i, String str, String str2, String str3) {
        String str4;
        if (context == null) {
            return;
        }
        if (i != 116) {
            try {
                if (SystemClock.elapsedRealtime() < Long.parseLong(C0022l.b("sys.evl.cphold"))) {
                    b("vehicle: " + str3 + " held back after a switch, screen kept");
                    return;
                }
            } catch (Throwable unused) {
            }
        }
        try {
            str4 = a(context);
        } catch (Throwable unused2) {
            str4 = null;
        }
        boolean equals = "com.android.btsettings".equals(str4);
        boolean isAa = (i == 116);
        long now = SystemClock.elapsedRealtime();
        boolean aaAllowed = isAa && (now - lastAaOpenAt >= 3000L);
        if (equals || aaAllowed || (!c && now <= a)) {
            c = true;
            if (isAa) {
                lastAaOpenAt = now;
            }
            new Handler(Looper.getMainLooper()).postDelayed(new RunnableC0016i(context, str, equals, str3, i, str2), 300L);
        }
    }

    static boolean g() {
        BufferedReader bufferedReader = null;
        try {
            bufferedReader = new BufferedReader(new FileReader(b));
            while (true) {
                String readLine = bufferedReader.readLine();
                if (readLine == null) {
                    return true;
                }
                if (readLine.trim().equals("focus=0")) {
                    return false;
                }
            }
        } catch (Throwable unused) {
            return true;
        } finally {
            if (bufferedReader != null) {
                try {
                    bufferedReader.close();
                } catch (Throwable unused2) {
                }
            }
        }
    }
}
