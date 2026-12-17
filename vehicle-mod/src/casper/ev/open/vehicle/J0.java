package casper.ev.open.vehicle;

import android.os.Binder;
import hmgapi.hook.MethodHook;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Member;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/* loaded from: classes.dex */
final class J0 {
    static final String a = "sys.evl.tbtlog";
    static final String b = "/data/local/tmp/evl-tbt.log";
    static final long c = 41943040;
    static Method e;
    static FileOutputStream f;
    static long g;
    static final String[] d = {"updateNavigation", "updateTP", "updateNaviWarnDist", "requestBTClearTP"};
    static final Map<Integer, String> h = new HashMap();

    private J0() {
    }

    static String a() {
        int callingPid = Binder.getCallingPid();
        String str = h.get(Integer.valueOf(callingPid));
        if (str != null) {
            return str;
        }
        String valueOf = String.valueOf(callingPid);
        try {
            FileInputStream fileInputStream = new FileInputStream("/proc/" + callingPid + "/cmdline");
            byte[] bArr = new byte[128];
            int read = fileInputStream.read(bArr);
            fileInputStream.close();
            int i = 0;
            while (i < read && bArr[i] != 0) {
                i++;
            }
            if (i > 0) {
                valueOf = new String(bArr, 0, i, "UTF-8");
            }
        } catch (Throwable unused) {
        }
        Map<Integer, String> map = h;
        if (map.size() > 200) {
            map.clear();
        }
        map.put(Integer.valueOf(callingPid), valueOf);
        return valueOf;
    }

    static boolean b() {
        try {
            if (e == null) {
                e = Class.forName("android.os.SystemProperties").getMethod("get", String.class, String.class);
            }
            return "1".equals(e.invoke(null, a, ""));
        } catch (Throwable unused) {
            return false;
        }
    }

    static void c() {
        try {
            Object r3 = Class.forName("android.os.ServiceManager").getMethod("getService", String.class).invoke(null, "com.hkmc.micom.cluster");
            if (r3 == null) {
                Entry.t.log("vehicle: tbt record - no cluster service");
                return;
            }
            Method method = Class.forName("hmgapi.hook.Bridge", false, J0.class.getClassLoader()).getMethod("hookMethod", Member.class, MethodHook.class);
            I0 i0 = new I0();
            int i = 0;
            for (Class<?> cls = r3.getClass(); cls != null && cls != Object.class; cls = cls.getSuperclass()) {
                for (Method method2 : cls.getDeclaredMethods()) {
                    if (!Modifier.isAbstract(method2.getModifiers()) && e(method2.getName())) {
                        method.invoke(null, method2, i0);
                        i++;
                    }
                }
                if (i > 0) {
                    break;
                }
            }
            Entry.t.log("vehicle: tbt record ready (" + i + " calls, setprop " + a + " 1 to record)");
        } catch (Throwable th) {
            Entry.t.error("vehicle: tbt record", th);
        }
    }

    static void d(StringBuilder sb, Object obj, int i) {
        if (obj == null) {
            sb.append("null");
            return;
        }
        int i2 = 0;
        if (obj instanceof byte[]) {
            byte[] bArr = (byte[]) obj;
            sb.append("x");
            int length = bArr.length;
            while (i2 < length) {
                byte b2 = bArr[i2];
                sb.append(Character.forDigit((b2 & 255) >> 4, 16));
                sb.append(Character.forDigit(b2 & 15, 16));
                i2++;
            }
            return;
        }
        if (obj instanceof String) {
            sb.append('\"');
            sb.append(((String) obj).replace("\n", "\\n"));
            sb.append('\"');
            return;
        }
        if ((obj instanceof Number) || (obj instanceof Boolean) || (obj instanceof Character)) {
            sb.append(obj);
            return;
        }
        if (obj.getClass().isArray()) {
            int length2 = Array.getLength(obj);
            sb.append('[');
            while (i2 < length2 && i2 < 64) {
                if (i2 > 0) {
                    sb.append(' ');
                }
                d(sb, Array.get(obj, i2), i + 1);
                i2++;
            }
            sb.append(']');
            return;
        }
        if (i > 2) {
            sb.append(obj.getClass().getSimpleName());
            return;
        }
        sb.append(obj.getClass().getSimpleName());
        sb.append('{');
        boolean z = true;
        for (Class<?> cls = obj.getClass(); cls != null && cls != Object.class; cls = cls.getSuperclass()) {
            for (Field field : cls.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers())) {
                    try {
                        field.setAccessible(true);
                        if (!z) {
                            sb.append(' ');
                        }
                        try {
                            sb.append(field.getName());
                            sb.append('=');
                            d(sb, field.get(obj), i + 1);
                        } catch (Throwable unused) {
                        }
                        z = false;
                    } catch (Throwable unused2) {
                    }
                }
            }
        }
        sb.append('}');
    }

    static boolean e(String str) {
        for (String str2 : d) {
            if (str.startsWith(str2)) {
                return true;
            }
        }
        return false;
    }

    static synchronized void f(String str, Object[] objArr) throws Exception {
        synchronized (J0.class) {
            try {
                if (g > c) {
                    return;
                }
                if (f == null) {
                    File file = new File(b);
                    g = file.length();
                    f = new FileOutputStream(file, true);
                }
                StringBuilder sb = new StringBuilder(160);
                sb.append(new SimpleDateFormat("HH:mm:ss.SSS", Locale.US).format(new Date()));
                sb.append(' ');
                sb.append(a());
                sb.append(' ');
                sb.append(str);
                sb.append('(');
                if (objArr != null) {
                    for (int i = 0; i < objArr.length; i++) {
                        if (i > 0) {
                            sb.append(',');
                        }
                        d(sb, objArr[i], 0);
                    }
                }
                sb.append(")\n");
                byte[] r6 = sb.toString().getBytes("UTF-8");
                f.write(r6);
                f.flush();
                g += r6.length;
            } catch (Throwable th) {
                throw th;
            }
        }
    }
}
