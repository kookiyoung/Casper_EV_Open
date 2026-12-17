package casper.ev.open.vehicle;

import android.os.SystemClock;
import hmgapi.hook.MethodHook;
import hmgapi.hook.ModContext;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.lang.reflect.Field;
import java.lang.reflect.Member;
import java.lang.reflect.Method;
import java.util.Locale;

/* renamed from: casper.ev.open.vehicle.l, reason: case insensitive filesystem */
/* loaded from: classes.dex */
final class C0022l {
    static final String a = "com.android.bluetooth";
    static final String b = "sys.evl.aa";
    static final String c = "sys.evl.cp";
    static Method d = null;
    static Method e = null;
    static boolean f = false;
    static boolean g = false;
    static final long h = 90000;
    static long i;
    static boolean j;

    private C0022l() {
    }

    static void a(String str, String str2) {
        try {
            BufferedReader bufferedReader = new BufferedReader(new FileReader("/proc/self/cmdline"));
            try {
                String readLine = bufferedReader.readLine();
                if (readLine == null) {
                    return;
                }
                int indexOf = readLine.indexOf(0);
                if (indexOf >= 0) {
                    readLine = readLine.substring(0, indexOf);
                }
                if (str2.equals(readLine.trim()) && "1".equals(b(str))) {
                    e(str, false);
                    ModContext modContext = Entry.t;
                    if (modContext != null) {
                        modContext.log("vehicle: " + str + " left at 1 by an earlier " + str2 + " process, cleared");
                    }
                }
            } finally {
                bufferedReader.close();
            }
        } catch (Throwable unused) {
        }
    }

    static String b(String str) {
        try {
            if (d == null) {
                d = Class.forName("android.os.SystemProperties").getMethod("get", String.class, String.class);
            }
            return (String) d.invoke(null, str, "");
        } catch (Throwable unused) {
            return "";
        }
    }

    static boolean c() {
        if (g() || j()) {
            return true;
        }
        return "1".equals(b("persist.sys.evl.usbpp")) && SystemClock.elapsedRealtime() < h;
    }

    static void d(ClassLoader classLoader) throws Exception {
        if (f) {
            return;
        }
        f = true;
        Class<?> cls = Class.forName("com.broadcom.bt.service.avrcp.AvrcpControllerService", false, classLoader);
        Field declaredField = cls.getDeclaredField("mIsAutoTransForm");
        declaredField.setAccessible(true);
        Class.forName("hmgapi.hook.Bridge", false, C0022l.class.getClassLoader()).getMethod("hookMethod", Member.class, MethodHook.class).invoke(null, cls.getDeclaredMethod("checkAutoTransFormLastValue", null), new C0020k(declaredField));
    }

    static void e(String str, boolean z) {
        try {
            if (e == null) {
                e = Class.forName("android.os.SystemProperties").getMethod("set", String.class, String.class);
            }
            e.invoke(null, str, z ? "1" : "0");
        } catch (Throwable th) {
            ModContext modContext = Entry.t;
            if (modContext != null) {
                modContext.error("vehicle: projection mark " + str, th);
            }
        }
    }

    static void f(String str, String str2) {
        try {
            if (e == null) {
                e = Class.forName("android.os.SystemProperties").getMethod("set", String.class, String.class);
            }
            e.invoke(null, str, str2);
        } catch (Throwable th) {
            ModContext modContext = Entry.t;
            if (modContext != null) {
                modContext.error("vehicle: set " + str, th);
            }
        }
    }

    static boolean g() {
        return "1".equals(b(b)) || "1".equals(b(c));
    }

    static String h(String str) {
        String str2 = "";
        BufferedReader bufferedReader = null;
        try {
            BufferedReader bufferedReader2 = new BufferedReader(new FileReader(str));
            try {
                String readLine = bufferedReader2.readLine();
                if (readLine != null) {
                    str2 = readLine.trim().toLowerCase(Locale.US);
                }
                try {
                    bufferedReader2.close();
                } catch (Throwable unused) {
                }
                return str2;
            } catch (Throwable unused2) {
                bufferedReader = bufferedReader2;
                if (bufferedReader != null) {
                    try {
                        bufferedReader.close();
                    } catch (Throwable unused3) {
                    }
                }
                return "";
            }
        } catch (Throwable unused4) {
            return "";
        }
    }

    static void i() {
        f("persist.sys.evl.usbpp", j() ? "1" : "0");
    }

    static boolean j() {
        File[] listFiles;
        long elapsedRealtime = SystemClock.elapsedRealtime();
        if (elapsedRealtime - i < 2000) {
            return j;
        }
        i = elapsedRealtime;
        boolean contains = b("sys.usb.config").contains("carplay");
        if (!contains && (listFiles = new File("/sys/bus/usb/devices").listFiles()) != null) {
            for (File file : listFiles) {
                String h2 = h(file.getPath() + "/idVendor");
                if (h2.equals("05ac") || (h2.equals("18d1") && h(file.getPath() + "/idProduct").startsWith("2d0"))) {
                    contains = true;
                    break;
                }
            }
        }
        j = contains;
        return contains;
    }
}
