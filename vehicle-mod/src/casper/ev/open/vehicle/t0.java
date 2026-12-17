package casper.ev.open.vehicle;

import android.content.Context;
import android.os.SystemClock;
import hmgapi.hook.MethodHook;
import hmgapi.hook.ModContext;
import java.io.File;
import java.io.FileInputStream;
import java.lang.reflect.Member;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/* loaded from: classes.dex */
final class t0 {
    static final String a = "com.daudio.app.phoneprojection";
    static boolean b = false;
    static volatile boolean c = false;
    static volatile boolean d = false;
    static final String e = "com.android.btsettings";
    static volatile boolean f;

    private t0() {
    }

    static boolean a(MethodHook.Param param, Method method, String str) {
        String str2;
        if (str == null || f || SystemClock.elapsedRealtime() > 120000) {
            return false;
        }
        try {
            if (SystemClock.elapsedRealtime() < Long.parseLong(C0022l.b("sys.evl.cphold"))) {
                return false;
            }
        } catch (Throwable unused) {
        }
        String b2 = C0022l.b("persist.sys.evl.cpphone");
        String b3 = C0022l.b("sys.evl.order");
        if (b3 == null || b3.length() < 17) {
            b3 = e();
        }
        if (b2 == null || b2.length() < 17 || b3 == null || str.equalsIgnoreCase(b2)) {
            return false;
        }
        String[] split = b3.split(";");
        int length = split.length;
        int i = 0;
        while (true) {
            if (i >= length) {
                str2 = null;
                break;
            }
            String str3 = split[i];
            if (str3.trim().length() >= 17) {
                str2 = str3.trim();
                break;
            }
            i++;
        }
        if (str2 == null || !str2.equalsIgnoreCase(b2)) {
            return false;
        }
        f = true;
        param.setResult((Object) null);
        Object obj = param.thisObject;
        Object[] objArr = (Object[]) param.args.clone();
        d("vehicle: start-up: iPhone first in the device list, Android Auto for " + str + " waits for CarPlay");
        new Thread(new s0(str, method, obj, objArr), "evl-pp-boot").start();
        return true;
    }

    static MethodHook b(Context context, Method method) {
        return new C0033q0(method, context);
    }

    static void c(Context context, ClassLoader classLoader) throws Exception {
        Class<?> cls;
        char c2;
        boolean z;
        if (b) {
            return;
        }
        b = true;
        Class<?> cls2 = Class.forName("com.daudio.app.phoneprojection.wireless.service.WirelessPhoneProjectionService", false, classLoader);
        Method method = Class.forName("hmgapi.hook.Bridge", false, t0.class.getClassLoader()).getMethod("hookMethod", Member.class, MethodHook.class);
        Method[] declaredMethods = cls2.getDeclaredMethods();
        int length = declaredMethods.length;
        int i = 0;
        int i2 = 0;
        for (int idx = 0; idx < length; idx++) {
            cls = Integer.TYPE;
            Method method2 = declaredMethods[idx];
            Class<?>[] parameterTypes = method2.getParameterTypes();
            boolean isConnectPP = method2.getName().equals("connectPP");
            boolean isStaticA = method2.getName().equals("a")
                && Modifier.isStatic(method2.getModifiers())
                && parameterTypes.length == 5
                && parameterTypes[0] == cls2
                && parameterTypes[1] == cls
                && parameterTypes[2] == String.class
                && parameterTypes[3] == String.class
                && parameterTypes[4] == cls;
            boolean isMemberF = method2.getName().equals("f")
                && !Modifier.isStatic(method2.getModifiers())
                && parameterTypes.length == 2
                && parameterTypes[0] == String.class
                && parameterTypes[1] == String.class;
            if (isConnectPP || isStaticA || isMemberF) {
                method.invoke(null, method2, b(context, method2));
                i2++;
            }
        }
        cls = Integer.TYPE;
        Method[] declaredMethods2 = cls2.getDeclaredMethods();
        for (Method method3 : declaredMethods2) {
            Class<?>[] parameterTypes2 = method3.getParameterTypes();
            if (method3.getName().equals("a") && parameterTypes2.length == 3 && parameterTypes2[0].getName().equals("android.phoneprojection.WLDeviceInfo") && parameterTypes2[1] == cls && parameterTypes2[2] == Boolean.TYPE) {
                method.invoke(null, method3, new C0027n0());
                i2++;
            }
        }
        if (i2 == 0) {
            throw new IllegalStateException("connect path not found");
        }
        d("vehicle: phone switch hooks " + i2);
    }

    static void d(String str) {
        try {
            ModContext modContext = Entry.t;
            if (modContext != null) {
                modContext.log(str);
            }
        } catch (Throwable unused) {
        }
    }

    static String e() {
        File file;
        int indexOf;
        int i;
        try {
            File[] listFiles = new File("/securedata/com.android.bluetooth").listFiles();
            int i2 = 0;
            if (listFiles != null) {
                file = null;
                for (File file2 : listFiles) {
                    if (file2.getName().startsWith("btcm_device_data") && file2.getName().endsWith(".xml") && (file == null || file2.lastModified() > file.lastModified())) {
                        file = file2;
                    }
                }
            } else {
                file = null;
            }
            if (file == null) {
                return null;
            }
            int length = (int) file.length();
            byte[] bArr = new byte[length];
            FileInputStream fileInputStream = new FileInputStream(file);
            while (i2 < length) {
                try {
                    int read = fileInputStream.read(bArr, i2, length - i2);
                    if (read < 0) {
                        break;
                    }
                    i2 += read;
                } catch (Throwable th) {
                    fileInputStream.close();
                    throw th;
                }
            }
            fileInputStream.close();
            String str = new String(bArr, "ISO-8859-1");
            int indexOf2 = str.indexOf("auto_connection_order");
            if (indexOf2 >= 0 && (indexOf = str.indexOf(116, indexOf2 + 21)) >= 0 && (i = indexOf + 3) <= str.length()) {
                int i3 = ((bArr[indexOf + 2] & 255) | ((bArr[indexOf + 1] & 255) << 8)) + i;
                if (i3 > str.length()) {
                    return null;
                }
                return str.substring(i, i3);
            }
            return null;
        } catch (Throwable unused) {
            return null;
        }
    }

    static boolean f(Context context, String str) {
        if (C0022l.j()) {
            d("vehicle: phone switch to " + str + " not done: CarPlay is on USB, it stays (stock refusal)");
            return false;
        }
        String a2 = C0018j.a(context);
        if (a2 == null || e.equals(a2) || a.equals(a2)) {
            return true;
        }
        d("vehicle: phone switch to " + str + " not done: not picked by the owner (front " + a2 + "), CarPlay stays");
        return false;
    }
}
