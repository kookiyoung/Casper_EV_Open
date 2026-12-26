package casper.ev.open.vehicle;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.IBinder;
import android.os.ParcelFileDescriptor;
import dalvik.system.PathClassLoader;
import hmgapi.hook.LoadedApp;
import hmgapi.hook.ModContext;
import hmgapi.hook.ModEntry;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* loaded from: classes.dex */
public final class Entry extends ModEntry {
    static volatile String I = null;
    static volatile long J = 0;
    static volatile boolean dumpRunning = false;
    static final String[] K;
    static final String[] L;
    static final String[][] M;
    static volatile float N = 0.0f;
    static final String[] O;
    static final String[][] P;
    static final String[] Q;
    static final HashMap<String, Object> R;
    static final String a = "casper.ev.open.vehicle";
    static final String b = "casper.ev.open.vehicle.IVehicle";
    static final int c = 1;
    static final int d = 2;
    static final int e = 3;
    static final int f = 4;
    static final int g = 5;
    static final int h = 6;
    static final int i = 7;
    static final int j = 8;
    static ClassLoader m = null;
    static final int n = 45;
    static volatile boolean s;
    static ModContext t;
    static Context u;
    static long x;
    static final String[] k = {"res_weather_info_from_cds_to_tmu", "com.daudio.app.connectivity.action.BT", "android.intent.action.daudio.connectivity.carplay.splitscreenview", "com.broadcom.bt.hfdevice.hfbtcm.action.BTCM_HFP_ICON_INFO", "com.broadcom.bt.hfdevice.hfbtcm.action.BTCM_A2DP_ICON_INFO", "com.broadcom.bt.avrcp.profile.action.PLAY_INFO", "com.broadcom.bt.avrcp.profile.action.CURRENT_PLAY_POSITION", "com.android.music.playstatechanged", "com.android.music.metachanged"};
    static final Map<String, String> l = new LinkedHashMap();
    static final int[] o = {257, 261, 258, 259, 260};
    static final int[] p = {61831, 61833, 61841, 61836, 61834, 61835};
    static String q = null;
    static int r = 0;
    static int v = -1;
    static int w = -1;
    static String y = "";
    static final Object z = new Object();
    static final HashMap<String, Object> A = new HashMap<>();
    static final HashMap<String, Object> B = new HashMap<>();
    static final NoSuchMethodException C = new NoSuchMethodException("cached miss");
    static final NoSuchFieldException D = new NoSuchFieldException("cached miss");
    static final Pattern E = Pattern.compile("^\\s*(m(Drv|Pas|RL|RR)(Unlock|Opened)State|mTrunkOpenedState|mDrMode|mAcOnOff|mAuto|mMainBlowerLevel|mDrTempC|mAmbientTempC|mOpStatus|mDisplaySoc|fastCharging|mChgSts|mStdCha|evRdy|VCU_UTILMODUSMSTA|CF_LDC_12VCHARGE|mNotCharQuickRemTimeEV|mNotCharEVSERemTimeEV|mNotCharICCBRemTimeDOM|targetSoc_slow|targetSoc_quick|CHRG_V2XDISCHRGLIMSOCVAL_SYNC|BmsEvEnergyCapa|power_e_comp|power_OtherECU|mAvgFCI|mAvgFCL_DrInfo|mChargingIntegratedRemTime|VCMS_PWRDIS|mIntake|dte_slow|dte_quick|XEV_BATHEATPWRMONCON_W|mDriverOnly|mArClnIND|mAutoDefogBlink|mMltAutoBlrTxt)\\s*[:=]\\s*(\\S+)");
    static final Pattern F = Pattern.compile("^\\s*(Speed limit|Warning Zone|OverspeedAlarm|CompassDegree|Display Type)\\s*=\\s*(.*?)\\s*$");
    static final String[] G = {"Speed limit", "spdLimit", "Warning Zone", "warnZone", "OverspeedAlarm", "overspeed", "CompassDegree", "compass", "Display Type", "naviType"};
    static final Object H = new Object();

    static {
        String[] strArr = {"mDrvUnlockState", "mPasUnlockState", "mRLUnlockState", "mRRUnlockState", "mDrvOpenedState", "mPasOpenedState", "mRLOpenedState", "mRROpenedState", "mTrunkOpenedState"};
        K = strArr;
        String[] strArr2 = {"mDrMode", "mAcOnOff", "mAuto", "mMainBlowerLevel", "mDrTempC", "mIntake", "mOpStatus", "mDriverOnly", "mArClnIND", "mAutoDefogBlink", "mMltAutoBlrTxt"};
        L = strArr2;
        M = new String[strArr.length + strArr2.length][];
        int length = strArr.length;
        int i2 = 0;
        int i3 = 0;
        while (i2 < length) {
            String str = strArr[i2];
            String[][] strArr3 = M;
            int i4 = i3 + c;
            strArr3[i3] = new String[]{str};
            i2 += c;
            i3 = i4;
        }
        String[] strArr4 = L;
        int length2 = strArr4.length;
        int i5 = 0;
        while (i5 < length2) {
            String str2 = strArr4[i5];
            String[][] strArr5 = M;
            int i6 = i3 + c;
            strArr5[i3] = new String[]{str2};
            i5 += c;
            i3 = i6;
        }
        N = -1.0f;
        O = new String[]{"mDefoggerState"};
        P = new String[][]{new String[]{"mDrvWdwDetailOpenState"}, new String[]{"mAstWdwDetailOpenState"}, new String[]{"mRLWdwDetailOpenState"}, new String[]{"mRRWdwDetailOpenState"}};
        Q = new String[]{"mStWheelHeatState", "stwheelHeatingState", "mHeatStrWheelStatus"};
        R = new HashMap<>();
    }

    static void A(StringBuilder sb, Object obj) {
        Object obj2;
        String[] strArr = {"winDrv", "winPas", "winRL", "winRR"};
        try {
            obj2 = w("com.hkmc.vr");
        } catch (Throwable unused) {
            obj2 = null;
        }
        for (int i2 = 0; i2 < f; i2 += c) {
            String[] strArr2 = P[i2];
            Object l2 = obj2 != null ? l(obj2, strArr2) : null;
            if (l2 == null) {
                l2 = l(obj, strArr2);
            }
            if (l2 instanceof Number) {
                sb.append(strArr[i2]);
                sb.append('=');
                sb.append(((Number) l2).intValue());
                sb.append('\n');
            }
        }
    }

    static boolean a(int i2) {
        Context context;
        Context context2;
        if (i2 == 0 || i2 == 1000 || i2 == 2000) {
            return true;
        }
        if (v < 0 && (context2 = u) != null) {
            try {
                v = context2.getPackageManager().getApplicationInfo("casper.ev.open.app", 0).uid;
            } catch (Throwable unused) {
            }
        }
        if (w < 0 && (context = u) != null) {
            try {
                w = context.getPackageManager().getApplicationInfo("casper.ev.open.panel", 0).uid;
            } catch (Throwable unused2) {
            }
        }
        return i2 == v || i2 == w;
    }

    static synchronized String b() throws Exception {
        int i2;
        boolean z2;
        synchronized (Entry.class) {
            long currentTimeMillis = System.currentTimeMillis();
            if (currentTimeMillis - x < 4000) {
                return y;
            }
            Object c2 = c(c(w("tm_hscan_service"), "getVrmManager", new Object[0]), "getDiagManager", new Object[0]);
            if (Boolean.TRUE.equals(i(c2, "mIsRuningDiag"))) {
                return "busy=1\n" + y;
            }
            Object i3 = i(c2, "mFrameMgr");
            Method[] declaredMethods = i3.getClass().getDeclaredMethods();
            int length = declaredMethods.length;
            Method method = null;
            Method method2 = null;
            for (int i4 = 0; i4 < length; i4 += c) {
                Method method3 = declaredMethods[i4];
                if (method3.getName().equals("sendTPSingleFrame")) {
                    method = method3;
                }
                if (method3.getName().equals("setReceivedStatus")) {
                    method2 = method3;
                }
            }
            method.setAccessible(true);
            method2.setAccessible(true);
            StringBuilder sb = new StringBuilder();
            synchronized (i3) {
                try {
                    int[] iArr = o;
                    int length2 = iArr.length;
                    int i5 = 0;
                    while (true) {
                        if (i5 < length2) {
                            int i6 = iArr[i5];
                            if (Boolean.TRUE.equals(i(c2, "mIsRuningDiag"))) {
                                sb.append("busy=1\n");
                                break;
                            }
                            sb.append(u(c2, i3, method, method2, i6));
                            i5 += c;
                        } else if (q == null && (i2 = r) < e) {
                            r = i2 + c;
                            StringBuilder sb2 = new StringBuilder();
                            int[] iArr2 = p;
                            int length3 = iArr2.length;
                            int i7 = 0;
                            boolean z3 = false;
                            while (true) {
                                if (i7 >= length3) {
                                    z2 = z3;
                                    break;
                                }
                                int i8 = iArr2[i7];
                                if (Boolean.TRUE.equals(i(c2, "mIsRuningDiag"))) {
                                    z2 = false;
                                    break;
                                }
                                String u2 = u(c2, i3, method, method2, i8);
                                if (!u2.contains("=status")) {
                                    z3 = true;
                                }
                                sb2.append(u2);
                                i7 += c;
                            }
                            if (z2) {
                                q = sb2.toString();
                            }
                            break;
                        } else {
                            break;
                        }
                    }
                } finally {
                }
            }
            String str = q;
            if (str != null) {
                sb.append(str);
            }
            x = currentTimeMillis;
            String sb3 = sb.toString();
            y = sb3;
            return sb3;
        }
    }

    static Object c(Object obj, String str, Object... objArr) throws Exception {
        Method s2 = s(obj.getClass(), str, objArr.length);
        if (s2 != null) {
            return s2.invoke(obj, objArr);
        }
        throw C;
    }

    static void d(StringBuilder sb) {
        String h2 = h("com.hkmc.micom.cluster");
        if (h2 == null) {
            return;
        }
        boolean[] zArr = new boolean[G.length / d];
        String[] split = h2.split("\n");
        int length = split.length;
        for (int i2 = 0; i2 < length; i2 += c) {
            Matcher matcher = F.matcher(split[i2]);
            if (matcher.find()) {
                int i3 = 0;
                while (true) {
                    String[] strArr = G;
                    if (i3 < strArr.length) {
                        if (strArr[i3].equals(matcher.group(c))) {
                            int i4 = i3 / d;
                            if (!zArr[i4]) {
                                zArr[i4] = true;
                                String y2 = y(matcher.group(c), matcher.group(d));
                                sb.append(strArr[i3 + c]);
                                sb.append('=');
                                sb.append(y2);
                                sb.append('\n');
                            }
                        }
                        i3 += d;
                    } else {
                        break;
                    }
                }
            }
        }
    }

    static void e(StringBuilder sb, String str, Object obj, int i2) {
        if (sb.length() > 20000) {
            return;
        }
        if (obj == null) {
            sb.append(str);
            sb.append("=null\n");
            return;
        }
        Class<?> cls = obj.getClass();
        if ((obj instanceof CharSequence) || (obj instanceof Number) || (obj instanceof Boolean) || (obj instanceof Character) || cls.isEnum()) {
            sb.append(str);
            sb.append('=');
            sb.append(String.valueOf(obj).replace('\n', ' '));
            sb.append('\n');
            return;
        }
        if (obj instanceof byte[]) {
            sb.append(str);
            sb.append('=');
            sb.append(o((byte[]) obj));
            sb.append('\n');
            return;
        }
        int i3 = 0;
        if (cls.isArray()) {
            int length = Array.getLength(obj);
            while (i3 < length && i3 < 12) {
                e(sb, str + "[" + i3 + "]", Array.get(obj, i3), i2 + c);
                i3 += c;
            }
            return;
        }
        if (obj instanceof List) {
            List list = (List) obj;
            while (i3 < list.size() && i3 < 12) {
                e(sb, str + "[" + i3 + "]", list.get(i3), i2 + c);
                i3 += c;
            }
            return;
        }
        if (obj instanceof Bundle) {
            Bundle bundle = (Bundle) obj;
            for (String str2 : bundle.keySet()) {
                e(sb, str + "." + str2, bundle.get(str2), i2 + c);
            }
            return;
        }
        if (i2 >= h) {
            sb.append(str);
            sb.append('=');
            sb.append(String.valueOf(obj).replace('\n', ' '));
            sb.append('\n');
            return;
        }
        while (cls != null && cls != Object.class) {
            Field[] declaredFields = cls.getDeclaredFields();
            int length2 = declaredFields.length;
            for (int i4 = 0; i4 < length2; i4 += c) {
                Field field = declaredFields[i4];
                if (!Modifier.isStatic(field.getModifiers())) {
                    try {
                        field.setAccessible(true);
                        e(sb, str + "." + field.getName(), field.get(obj), i2 + c);
                    } catch (Throwable unused) {
                    }
                }
            }
            cls = cls.getSuperclass();
        }
    }

    static synchronized String f(int i2, byte[] bArr) throws Exception {
        String str;
        synchronized (Entry.class) {
            if (i2 < 32 || i2 > 63) {
                return "bad ecu";
            }
            if (bArr.length == e && bArr[0] == 34) {
                Object c2 = c(c(w("tm_hscan_service"), "getVrmManager", new Object[0]), "getDiagManager", new Object[0]);
                if (Boolean.TRUE.equals(i(c2, "mIsRuningDiag"))) {
                    return "busy";
                }
                Object i3 = i(c2, "mFrameMgr");
                Method[] declaredMethods = i3.getClass().getDeclaredMethods();
                int length = declaredMethods.length;
                Method method = null;
                Method method2 = null;
                for (int i4 = 0; i4 < length; i4 += c) {
                    Method method3 = declaredMethods[i4];
                    if (method3.getName().equals("sendTPSingleFrame")) {
                        method = method3;
                    }
                    if (method3.getName().equals("setReceivedStatus")) {
                        method2 = method3;
                    }
                }
                method.setAccessible(true);
                method2.setAccessible(true);
                byte[] bArr2 = new byte[bArr.length + e];
                bArr2[0] = -56;
                bArr2[c] = 0;
                byte b2 = (byte) i2;
                bArr2[d] = b2;
                System.arraycopy(bArr, 0, bArr2, e, bArr.length);
                synchronized (i3) {
                    try {
                        method2.invoke(i3, 0);
                        method.invoke(i3, Byte.valueOf(b2), Byte.valueOf(b2), bArr2);
                        method2.invoke(i3, 0);
                        int i5 = 0;
                        for (int i6 = 0; i6 < 30 && i5 == 0; i6 += c) {
                            Thread.sleep(50L);
                            i5 = ((Integer) c(i3, "getTpReceivedStatus", new Object[0])).intValue();
                        }
                        String o2 = i5 == c ? o((byte[]) c(i3, "getReceivedData", new Object[0])) : "status" + i5;
                        Thread.sleep(80L);
                        str = String.format("%02X:", Integer.valueOf(i2)) + o2;
                    } finally {
                    }
                }
                return str;
            }
            return "read only";
        }
    }

    static void g(StringBuilder sb, String str) {
        try {
            final IBinder iBinder = (IBinder) w(str);
            if (iBinder == null) {
                return;
            }
            final ParcelFileDescriptor[] pipe = ParcelFileDescriptor.createPipe();
            Thread writer = new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND);
                        iBinder.dump(pipe[1].getFileDescriptor(), new String[0]);
                    } catch (Throwable unused) {
                    } finally {
                        try {
                            pipe[1].close();
                        } catch (Throwable unused2) {
                        }
                    }
                }
            }, "evl-dw");
            writer.setDaemon(true);
            writer.start();
            BufferedReader br = new BufferedReader(new InputStreamReader(new ParcelFileDescriptor.AutoCloseInputStream(pipe[0]), "UTF-8"), 8192);
            try {
                String line;
                int total = 0;
                while ((line = br.readLine()) != null) {
                    total += line.length() + 1;
                    Matcher matcher = E.matcher(line);
                    if (matcher.find()) {
                        sb.append(matcher.group(c));
                        sb.append('=');
                        sb.append(matcher.group(f));
                        sb.append('\n');
                    }
                    if (total >= 2000000) {
                        break;
                    }
                }
            } finally {
                try {
                    br.close();
                } catch (Throwable unused) {
                }
            }
        } catch (Throwable unused) {
            sb.append("dump_error=");
            sb.append(str);
            sb.append('\n');
        }
    }

    static String h(String str) {
        try {
            final IBinder iBinder = (IBinder) w(str);
            if (iBinder == null) {
                return null;
            }
            final ParcelFileDescriptor[] pipe = ParcelFileDescriptor.createPipe();
            Thread writer = new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND);
                        iBinder.dump(pipe[1].getFileDescriptor(), new String[0]);
                    } catch (Throwable unused) {
                    } finally {
                        try {
                            pipe[1].close();
                        } catch (Throwable unused2) {
                        }
                    }
                }
            }, "evl-dw2");
            writer.setDaemon(true);
            writer.start();
            BufferedReader br = new BufferedReader(new InputStreamReader(new ParcelFileDescriptor.AutoCloseInputStream(pipe[0]), "UTF-8"), 8192);
            StringBuilder out = new StringBuilder(4096);
            try {
                char[] buf = new char[4096];
                int n;
                while (out.length() < 200000 && (n = br.read(buf, 0, Math.min(buf.length, 200000 - out.length()))) > 0) {
                    out.append(buf, 0, n);
                }
            } finally {
                try {
                    br.close();
                } catch (Throwable unused) {
                }
            }
            return out.toString();
        } catch (Throwable unused) {
            return null;
        }
    }

    static Object i(Object obj, String str) throws Exception {
        Field j2 = j(obj.getClass(), str);
        if (j2 != null) {
            return j2.get(obj);
        }
        throw D;
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r2v2 */
    /* JADX WARN: Type inference failed for: r2v3, types: [java.lang.Object] */
    /* JADX WARN: Type inference failed for: r2v4, types: [java.lang.reflect.AccessibleObject, java.lang.reflect.Field] */
    static Field j(Class<?> cls, String str) {
        Object obj;
        Object obj2;
        Object r2;
        String str2 = cls.getName() + '#' + str;
        HashMap<String, Object> hashMap = B;
        synchronized (hashMap) {
            obj = hashMap.get(str2);
            obj2 = obj;
        }
        if (obj == null) {
            Object obj3 = z;
            while (true) {
                if (cls == null) {
                    r2 = obj3;
                    break;
                }
                try {
                    Field declaredField = cls.getDeclaredField(str);
                    declaredField.setAccessible(true);
                    r2 = declaredField;
                    break;
                } catch (NoSuchFieldException unused) {
                    cls = cls.getSuperclass();
                }
            }
            HashMap hashMap2 = B;
            synchronized (hashMap2) {
                hashMap2.put(str2, r2);
            }
            obj2 = r2;
        }
        if (obj2 == z) {
            return null;
        }
        return (Field) obj2;
    }

    static Object k(Object obj, String[] strArr, int i2, IdentityHashMap<Object, Boolean> identityHashMap) {
        Object i3 = null;
        if (obj != null && !identityHashMap.containsKey(obj)) {
            identityHashMap.put(obj, Boolean.TRUE);
            int length = strArr.length;
            for (int i4 = 0; i4 < length; i4 += c) {
                try {
                    i3 = i(obj, strArr[i4]);
                } catch (Throwable unused) {
                }
                if (i3 != null) {
                    return i3;
                }
            }
            if (i2 >= d) {
                return null;
            }
            for (Class<?> cls = obj.getClass(); cls != null && cls != Object.class; cls = cls.getSuperclass()) {
                Field[] declaredFields = cls.getDeclaredFields();
                int length2 = declaredFields.length;
                for (int i5 = 0; i5 < length2; i5 += c) {
                    Field field = declaredFields[i5];
                    if (!field.getType().isPrimitive() && field.getType().getName().startsWith("com.hkmc")) {
                        try {
                            field.setAccessible(true);
                            Object k2 = k(field.get(Modifier.isStatic(field.getModifiers()) ? null : obj), strArr, c + i2, identityHashMap);
                            if (k2 != null) {
                                return k2;
                            }
                        } catch (Throwable unused2) {
                            continue;
                        }
                    }
                }
            }
        }
        return null;
    }

    static Object l(Object obj, String[] strArr) {
        Object obj2;
        if (obj == null) {
            return null;
        }
        String str = obj.getClass().getName() + '|' + strArr[0];
        HashMap<String, Object> hashMap = R;
        synchronized (hashMap) {
            obj2 = hashMap.get(str);
        }
        if (obj2 instanceof Field[]) {
            try {
                Field[] fieldArr = (Field[]) obj2;
                int length = fieldArr.length;
                Object obj3 = obj;
                for (int i2 = 0; i2 < length; i2 += c) {
                    Field field = fieldArr[i2];
                    if (Modifier.isStatic(field.getModifiers())) {
                        obj3 = null;
                    }
                    obj3 = field.get(obj3);
                }
                if (obj3 != null) {
                    return obj3;
                }
            } catch (Throwable unused) {
            }
        } else if ((obj2 instanceof Long) && System.currentTimeMillis() - ((Long) obj2).longValue() < 30000) {
            return null;
        }
        ArrayList arrayList = new ArrayList();
        Object m2 = m(obj, strArr, 0, new IdentityHashMap(), arrayList);
        HashMap<String, Object> hashMap2 = R;
        synchronized (hashMap2) {
            try {
                hashMap2.put(str, m2 != null ? arrayList.toArray(new Field[0]) : Long.valueOf(System.currentTimeMillis()));
            } catch (Throwable th) {
                throw th;
            }
        }
        return m2;
    }

    static Object m(Object obj, String[] strArr, int i2, IdentityHashMap<Object, Boolean> identityHashMap, ArrayList<Field> arrayList) {
        if (obj != null && !identityHashMap.containsKey(obj)) {
            identityHashMap.put(obj, Boolean.TRUE);
            int length = strArr.length;
            for (int i3 = 0; i3 < length; i3 += c) {
                Field j2 = j(obj.getClass(), strArr[i3]);
                if (j2 != null) {
                    try {
                        Object obj2 = j2.get(obj);
                        if (obj2 != null) {
                            arrayList.add(j2);
                            return obj2;
                        }
                        continue;
                    } catch (Throwable unused) {
                        continue;
                    }
                }
            }
            if (i2 >= d) {
                return null;
            }
            for (Class<?> cls = obj.getClass(); cls != null && cls != Object.class; cls = cls.getSuperclass()) {
                Field[] declaredFields = cls.getDeclaredFields();
                int length2 = declaredFields.length;
                for (int i4 = 0; i4 < length2; i4 += c) {
                    Field field = declaredFields[i4];
                    if (!field.getType().isPrimitive() && field.getType().getName().startsWith("com.hkmc")) {
                        try {
                            field.setAccessible(true);
                            arrayList.add(field);
                            Object m2 = m(field.get(Modifier.isStatic(field.getModifiers()) ? null : obj), strArr, i2 + c, identityHashMap, arrayList);
                            if (m2 != null) {
                                return m2;
                            }
                            arrayList.remove(arrayList.size() - c);
                        } catch (Throwable unused2) {
                            if (!arrayList.isEmpty() && arrayList.get(arrayList.size() - c) == field) {
                                arrayList.remove(arrayList.size() - c);
                            }
                        }
                    }
                }
            }
        }
        return null;
    }

    static void n(StringBuilder sb) {
        String b2;
        try {
            Location location = null;
            Object invoke = Class.forName("android.app.ActivityThread").getMethod("currentActivityThread", null).invoke(null, null);
            LocationManager locationManager = (LocationManager) ((Context) invoke.getClass().getMethod("getSystemContext", null).invoke(invoke, null)).getSystemService("location");
            if (locationManager != null) {
                location = locationManager.getLastKnownLocation("gps");
            }
            if (location != null && location.hasBearing() && location.hasSpeed() && location.getSpeed() > 1.4f && System.currentTimeMillis() - location.getTime() < 10000) {
                float bearing = location.getBearing();
                if (N < 0.0f || Math.abs(bearing - N) >= 5.0f) {
                    C0022l.f("persist.sys.evl.heading", String.valueOf(Math.round(bearing)));
                    N = bearing;
                }
            } else if (N < 0.0f && (b2 = C0022l.b("persist.sys.evl.heading")) != null && b2.length() > 0) {
                N = Float.parseFloat(b2);
            }
        } catch (Throwable unused) {
        }
        if (N >= 0.0f) {
            sb.append("compass=");
            sb.append(N);
            sb.append('\n');
        }
    }

    static String o(byte[] bArr) {
        StringBuilder sb = new StringBuilder();
        if (bArr != null) {
            int length = bArr.length;
            for (int i2 = 0; i2 < length; i2 += c) {
                sb.append(String.format("%02X", Integer.valueOf(bArr[i2] & 255)));
            }
        }
        return sb.toString();
    }

    static void p() {
        if (u == null) {
            return;
        }
        try {
            m = new PathClassLoader("/system/app/HKMC_Weather.apk", Entry.class.getClassLoader());
        } catch (Throwable unused) {
        }
        IntentFilter intentFilter = new IntentFilter();
        String[] strArr = k;
        int length = strArr.length;
        for (int i2 = 0; i2 < length; i2 += c) {
            intentFilter.addAction(strArr[i2]);
        }
        u.registerReceiver(new C0001a0(), intentFilter);
        try {
            u.sendBroadcast(new Intent("req_weather_info_from_tmu_to_cds"));
        } catch (Throwable unused2) {
        }
    }

    static void q(StringBuilder sb) {
        n(sb);
        try {
            Object w2 = w("com.hkmc.micom.bcm");
            Object w3 = w("com.hkmc.micom.datc");
            int i2 = 0;
            while (true) {
                String[][] strArr = M;
                if (i2 >= strArr.length) {
                    return;
                }
                Object obj = i2 < K.length ? w2 : w3;
                if (obj != null) {
                    Object l2 = l(obj, strArr[i2]);
                    if ((l2 instanceof Number) || (l2 instanceof Boolean)) {
                        sb.append(strArr[i2][0]);
                        sb.append('=');
                        sb.append(l2);
                        sb.append('\n');
                    }
                }
                i2 += c;
            }
        } catch (Throwable unused) {
        }
    }

    static String r() {
        StringBuilder sb = new StringBuilder();
        Map<String, String> map = l;
        synchronized (map) {
            try {
                for (Map.Entry<String, String> entry : map.entrySet()) {
                    String[] split = entry.getValue().split("\n");
                    int length = split.length;
                    for (int i2 = 0; i2 < length; i2 += c) {
                        String str = split[i2];
                        if (str.length() > 0) {
                            sb.append(entry.getKey());
                            sb.append('|');
                            sb.append(str);
                            sb.append('\n');
                        }
                    }
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        return sb.toString();
    }

    static Method s(Class<?> cls, String str, int i2) {
        Object obj;
        String str2 = cls.getName() + '#' + str + '/' + i2;
        HashMap<String, Object> hashMap = A;
        synchronized (hashMap) {
            obj = hashMap.get(str2);
        }
        if (obj == null) {
            Object obj2 = z;
            loop0: while (true) {
                if (cls == null) {
                    obj = obj2;
                    break;
                }
                Method[] declaredMethods = cls.getDeclaredMethods();
                int length = declaredMethods.length;
                for (int i3 = 0; i3 < length; i3 += c) {
                    Method method = declaredMethods[i3];
                    if (method.getName().equals(str) && method.getParameterTypes().length == i2) {
                        method.setAccessible(true);
                        obj = method;
                        break loop0;
                    }
                }
                cls = cls.getSuperclass();
            }
            HashMap<String, Object> hashMap2 = A;
            synchronized (hashMap2) {
                hashMap2.put(str2, obj);
            }
        }
        if (obj == z) {
            return null;
        }
        return (Method) obj;
    }

    static void t(StringBuilder sb, String str, Object obj, String str2, Object... objArr) {
        try {
            sb.append(str);
            sb.append('=');
            sb.append(c(obj, str2, objArr));
            sb.append('\n');
        } catch (Throwable unused) {
        }
    }

    static String u(Object obj, Object obj2, Method method, Method method2, int i2) throws Exception {
        method.invoke(obj2, (byte) 45, (byte) 45, new byte[]{-56, 0, 45, 34, (byte) (i2 >> j), (byte) i2});
        method2.invoke(obj2, 0);
        int i3 = 0;
        for (int i4 = 0; i4 < 20 && i3 == 0; i4 += c) {
            Thread.sleep(50L);
            i3 = ((Integer) c(obj2, "getTpReceivedStatus", new Object[0])).intValue();
        }
        String o2 = i3 == c ? o((byte[]) c(obj2, "getReceivedData", new Object[0])) : "";
        Thread.sleep(80L);
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%04X", Integer.valueOf(i2)));
        sb.append("=");
        if (i3 != c) {
            o2 = "status" + i3;
        }
        sb.append(o2);
        sb.append("\n");
        return sb.toString();
    }

    static void v() {
        try {
            for (int i2 = 0; i2 < 180; i2 += c) {
                if (w("tm_hscan_service") != null) {
                    break;
                }
                Thread.sleep(1000L);
            }
            Class.forName("android.os.ServiceManager").getMethod("addService", String.class, IBinder.class).invoke(null, a, new BinderC0005c0());
            t.log("vehicle: service casper.ev.open.vehicle ready");
            p();
            Context context = u;
            if (context != null) {
                C0013g0.e(context);
            }
            L0.k();
            J0.c();
        } catch (Throwable th) {
            t.error("vehicle: register", th);
        }
    }

    static volatile Method sGetServiceMethod = null;
    static final java.util.concurrent.ConcurrentHashMap<String, Object> sSvcCache = new java.util.concurrent.ConcurrentHashMap<String, Object>();
    static volatile String cachedHudDumpFields = "";

    static Object w(String str) throws Exception {
        if (str == null) {
            return null;
        }
        Object cached = sSvcCache.get(str);
        if (cached != null) {
            if (!(cached instanceof IBinder) || ((IBinder) cached).isBinderAlive()) {
                return cached;
            }
            sSvcCache.remove(str);
        }
        Method m = sGetServiceMethod;
        if (m == null) {
            m = Class.forName("android.os.ServiceManager").getMethod("getService", String.class);
            sGetServiceMethod = m;
        }
        Object svc = m.invoke(null, str);
        if (svc != null) {
            sSvcCache.put(str, svc);
        }
        return svc;
    }

    private static String extractHudDumpFields(String dump) {
        if (dump == null || dump.length() == 0) {
            return "";
        }
        StringBuilder out = new StringBuilder(256);
        int start = 0;
        int len = dump.length();
        while (start < len) {
            int nl = dump.indexOf('\n', start);
            int end = nl < 0 ? len : nl;
            if (dump.regionMatches(start, "spdLimit=", 0, 9)
                    || dump.regionMatches(start, "warnZone=", 0, 9)
                    || dump.regionMatches(start, "overspeed=", 0, 10)
                    || dump.regionMatches(start, "mDisplaySoc=", 0, 12)
                    || dump.regionMatches(start, "range=", 0, 6)
                    || dump.regionMatches(start, "mRegen", 0, 6)
                    || dump.regionMatches(start, "regen", 0, 5)
                    || dump.regionMatches(start, "iPedal", 0, 6)
                    || dump.regionMatches(start, "scc", 0, 3)
                    || dump.regionMatches(start, "lfa", 0, 3)
                    || dump.regionMatches(start, "autoHold", 0, 8)
                    || dump.regionMatches(start, "avh", 0, 3)) {
                out.append(dump, start, end).append('\n');
            }
            if (nl < 0) {
                break;
            }
            start = nl + 1;
        }
        return out.toString();
    }

    static String x() throws Exception {
        StringBuilder sb = new StringBuilder();
        Object w2 = w("tm_hscan_service");
        if (w2 != null) {
            t(sb, "sas", w2, "getSasAngleVal", new Object[0]);
            t(sb, "pedal", w2, "getAccelPdlVal", new Object[0]);
            t(sb, "brake", w2, "getCylPrsrVal", new Object[0]);
            t(sb, "longg", w2, "getLongAccelVal", new Object[0]);
            t(sb, "range", w2, "ableDriveDistance", (byte) 0);
            t(sb, "bat12soc", w2, "getBatSoc", new Object[0]);
            t(sb, "bat12state", w2, "getBATSNSRState", new Object[0]);
            t(sb, "bat12inv", w2, "getBATSNSRInvalid", new Object[0]);
            t(sb, "bat12err", w2, "getBATSNSRError", new Object[0]);
            t(sb, "odo", w2, "getTotalMilege", new Object[0]);
            t(sb, "beltDrv", w2, "getDrvStBltSwSta", new Object[0]);
            t(sb, "beltPas", w2, "getAsstStBltSwSta", new Object[0]);
            t(sb, "beltDrvAlt", w2, "getDriverSeatBelt", new Object[0]);
            t(sb, "beltPasAlt", w2, "getPassengerSeatBelt", new Object[0]);
            t(sb, "occPas", w2, "getPassStOccSta", new Object[0]);
            t(sb, "lowL", w2, "getLeftLowLampStatus", new Object[0]);
            t(sb, "lowR", w2, "getRightLowLampStatus", new Object[0]);
            t(sb, "highL", w2, "getLeftHighLampStatus", new Object[0]);
            t(sb, "highR", w2, "getRightHighLampStatus", new Object[0]);
            t(sb, "stopL", w2, "getLeftStopLamp", new Object[0]);
            t(sb, "stopR", w2, "getRightStopLamp", new Object[0]);
            t(sb, "washer", w2, "getWasherFluidStatus", new Object[0]);
            t(sb, "beltRL", w2, "getRrLfgStBltSwSta", new Object[0]);
            t(sb, "beltRC", w2, "getRrCtrStBltSwSta", new Object[0]);
            t(sb, "beltRR", w2, "getRrRtStBltSwSta", new Object[0]);
            t(sb, "matRL", w2, "getRrLftSBRMATSwSta", new Object[0]);
            t(sb, "matRR", w2, "getRrRhtSBRMATSwSta", new Object[0]);
            t(sb, "mil", w2, "getActiveMILOnStatus", new Object[0]);
            t(sb, "bmsMil", w2, "getBMSMilStatus", new Object[0]);
            t(sb, "odoStart", w2, "getStartOdometer", (byte) 0);
            t(sb, "odoNow", w2, "getOdometer", (byte) 0);
            t(sb, "drvTime", w2, "getCarInfoEnginDriveTime", new Object[0]);
            t(sb, "engRun", w2, "getEngineRunningTime", new Object[0]);
            t(sb, "idleTime", w2, "getCarInfoEnginIdleTime", new Object[0]);
            t(sb, "gear", w2, "getGearPosition", new Object[0]);
            t(sb, "rangeAcOff", w2, "ableDistanceCaseAirConOff", new Object[0]);
            t(sb, "tpmsFL", w2, "getFrontLeftTirePressureStatus", new Object[0]);
            t(sb, "tpmsFR", w2, "getFrontRightTirePressureStatus", new Object[0]);
            t(sb, "tpmsRL", w2, "getRearLeftTirePressureStatus", new Object[0]);
            t(sb, "tpmsRR", w2, "getRearRightTirePressureStatus", new Object[0]);
        }
        L0.g(sb);
        try {
            Object w3 = w("com.hkmc.micom.bcm");
            if (w3 != null) {
                t(sb, "epb", w3, "getEpbStatus", new Object[0]);
                t(sb, "seatDrv", w3, "getDrvSeatHeatState", new Object[0]);
                t(sb, "seatPas", w3, "getAstSeatHeatState", new Object[0]);
                t(sb, "wdwDrv", w3, "getDrvWdwOpenState", new Object[0]);
                t(sb, "wdwPas", w3, "getAstWdwOpenState", new Object[0]);
                t(sb, "wdwRL", w3, "getRLWdwOpenState", new Object[0]);
                t(sb, "wdwRR", w3, "getRRWdwOpenState", new Object[0]);
                z(sb, w3);
                t(sb, "sunroof", w3, "getSunRoofOpnSta", new Object[0]);
                A(sb, w3);
            }
        } catch (Throwable unused) {
        }
        long currentTimeMillis = System.currentTimeMillis();
        String str = I;
        if (str != null) {
            sb.append(str);
        }
        if ((str == null || currentTimeMillis - J >= 4000) && !dumpRunning) {
            triggerAsyncDump();
        }
        q(sb);
        return sb.toString();
    }

    static void triggerAsyncDump() {
        synchronized (H) {
            if (dumpRunning) {
                return;
            }
            dumpRunning = true;
        }
        Thread bg = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND);
                    StringBuilder[] sbArr = {new StringBuilder(), new StringBuilder(), new StringBuilder(), new StringBuilder()};
                    String[] strArr = {"com.hkmc.micom.bcm", "com.hkmc.micom.datc", "com.hkmc.micom.hev", null};
                    Thread[] threadArr = new Thread[f];
                    for (int i2 = 0; i2 < f; i2 += c) {
                        Thread thread = new Thread(new RunnableC0003b0(strArr, i2, sbArr), "evl-dump-" + i2);
                        threadArr[i2] = thread;
                        thread.start();
                    }
                    for (int i3 = 0; i3 < f; i3 += c) {
                        try {
                            threadArr[i3].join(3000L);
                        } catch (InterruptedException unused2) {
                        }
                    }
                    StringBuilder sb2 = new StringBuilder();
                    for (int i4 = 0; i4 < f; i4 += c) {
                        StringBuilder sb3 = sbArr[i4];
                        synchronized (sb3) {
                            sb2.append((CharSequence) sb3);
                        }
                    }
                    String fullDump = sb2.toString();
                    cachedHudDumpFields = extractHudDumpFields(fullDump);
                    I = fullDump;
                    J = System.currentTimeMillis();
                } catch (Throwable unused) {
                } finally {
                    dumpRunning = false;
                }
            }
        }, "evl-dump-bg");
        bg.setDaemon(true);
        bg.start();
    }

    static volatile Object sSysSvcProxy = null;

    static Object getSystemServiceProxy() {
        Object cached = sSysSvcProxy;
        if (cached != null) {
            return cached;
        }
        try {
            IBinder binder = (IBinder) w("com.hkmc.micom.system");
            if (binder == null) {
                return null;
            }
            Class<?> stubCls = null;
            try {
                stubCls = Class.forName("com.hkmc.micom.ISystemService$Stub", false, ClassLoader.getSystemClassLoader());
            } catch (Throwable unused) {
            }
            if (stubCls == null) {
                for (String jarPath : new String[]{"/system/framework/automotive.jar", "/system/framework/com.hkmc.ext.hcan.jar"}) {
                    try {
                        ClassLoader cl = new PathClassLoader(jarPath, Entry.class.getClassLoader());
                        stubCls = Class.forName("com.hkmc.micom.ISystemService$Stub", false, cl);
                        m = cl;
                        break;
                    } catch (Throwable unused) {
                    }
                }
            }
            if (stubCls == null) {
                return null;
            }
            Object proxy = stubCls.getMethod("asInterface", IBinder.class).invoke(null, binder);
            sSysSvcProxy = proxy;
            return proxy;
        } catch (Throwable unused) {
            return null;
        }
    }

    /**
     * Real-time (<1ms) UID-1000 SML Ambient Light control via ISystemService.
     * op=1: brightness (1=OFF, 2..11=levels 1..10) -> setSMLConfiguration(5, val)
     * op=2: RGB color (bit24 + 24-bit RGB)         -> setSMLRGB(byte[]{b0,r}, byte[]{b0,g}, byte[]{b0,b})
     * op=3: drive-mode link (1=unlink, 2=link)     -> setSMLConfiguration(9, val)
     * op=4: request SML status broadcast           -> requestSMLStatus()
     */
    static String setAmbient(int op, int val) {
        try {
            Object proxy = getSystemServiceProxy();
            if (proxy != null) {
                if (op == 1) {
                    c(proxy, "setSMLConfiguration", 5, val);
                    return "ok";
                }
                if (op == 2) {
                    byte[] r = new byte[]{(byte) ((val >>> 24) & 1), (byte) (val >> 16)};
                    byte[] g = new byte[]{(byte) ((val >>> 25) & 1), (byte) (val >> 8)};
                    byte[] b = new byte[]{(byte) ((val >>> 26) & 1), (byte) val};
                    c(proxy, "setSMLRGB", r, g, b);
                    return "ok";
                }
                if (op == 3) {
                    c(proxy, "setSMLConfiguration", 9, val);
                    return "ok";
                }
                if (op == 4) {
                    c(proxy, "requestSMLStatus", new Object[0]);
                    return "ok";
                }
            }
            // Raw Binder fallback if HCAN Stub proxy is unavailable
            IBinder binder = (IBinder) w("com.hkmc.micom.system");
            if (binder == null) {
                return "no_binder";
            }
            android.os.Parcel data = android.os.Parcel.obtain();
            android.os.Parcel reply = android.os.Parcel.obtain();
            try {
                data.writeInterfaceToken("com.hkmc.micom.ISystemService");
                if (op == 1) {
                    data.writeInt(5);
                    data.writeInt(val);
                    if (binder.transact(77, data, reply, 0)) {
                        reply.readException();
                        return "ok";
                    }
                } else if (op == 2) {
                    data.writeByteArray(new byte[]{(byte) ((val >>> 24) & 1), (byte) (val >> 16)});
                    data.writeByteArray(new byte[]{(byte) ((val >>> 25) & 1), (byte) (val >> 8)});
                    data.writeByteArray(new byte[]{(byte) ((val >>> 26) & 1), (byte) val});
                    if (binder.transact(78, data, reply, 0)) {
                        reply.readException();
                        return "ok";
                    }
                } else if (op == 3) {
                    data.writeInt(9);
                    data.writeInt(val);
                    if (binder.transact(77, data, reply, 0)) {
                        reply.readException();
                        return "ok";
                    }
                } else if (op == 4) {
                    if (binder.transact(76, data, reply, 0)) {
                        reply.readException();
                        return "ok";
                    }
                }
            } finally {
                data.recycle();
                reply.recycle();
            }
            return "fail";
        } catch (Throwable th) {
            sSysSvcProxy = null;
            return "err:" + th.getClass().getSimpleName();
        }
    }

    static volatile boolean canProbeDone = false;
    static volatile java.lang.reflect.Method turnLeftM = null;
    static volatile Object turnLeftSvc = null;
    static volatile java.lang.reflect.Method turnRightM = null;
    static volatile Object turnRightSvc = null;
    static volatile java.lang.reflect.Method turnCombinedM = null;
    static volatile Object turnCombinedSvc = null;

    private static void ensureCanTurnProbe() {
        if (canProbeDone) {
            return;
        }
        canProbeDone = true;
        String[] svcNames = {"tm_hscan_service", "com.hkmc.micom.bcm"};
        for (int s = 0; s < svcNames.length; s++) {
            try {
                Object svc = w(svcNames[s]);
                if (svc == null) {
                    continue;
                }
                java.lang.reflect.Method[] ms = svc.getClass().getMethods();
                for (int i = 0; i < ms.length; i++) {
                    java.lang.reflect.Method mth = ms[i];
                    if (mth.getParameterTypes().length != 0 || mth.getDeclaringClass() == Object.class) {
                        continue;
                    }
                    String low = mth.getName().toLowerCase(java.util.Locale.US);
                    if (!(low.startsWith("get") || low.startsWith("is"))) {
                        continue;
                    }
                    if ((low.contains("turn") || low.contains("blink") || low.contains("tsig")) && low.contains("left") && turnLeftM == null) {
                        turnLeftM = mth;
                        turnLeftSvc = svc;
                    } else if ((low.contains("turn") || low.contains("blink") || low.contains("tsig")) && low.contains("right") && turnRightM == null) {
                        turnRightM = mth;
                        turnRightSvc = svc;
                    } else if ((low.contains("turnsignal") || low.contains("turnlamp") || low.contains("tsigstatus")) && turnCombinedM == null) {
                        turnCombinedM = mth;
                        turnCombinedSvc = svc;
                    }
                }
            } catch (Throwable unused) {
            }
        }
    }

    private static boolean isOnSignal(Object val) {
        if (val == null) {
            return false;
        }
        if (val instanceof Boolean) {
            return ((Boolean) val).booleanValue();
        }
        if (val instanceof Number) {
            return ((Number) val).intValue() > 0;
        }
        String s = String.valueOf(val).trim().toLowerCase(java.util.Locale.US);
        return "1".equals(s) || "true".equals(s) || "on".equals(s);
    }

    static volatile boolean evAdasProbeDone = false;
    static volatile java.lang.reflect.Method regenLvM = null;
    static volatile Object regenLvSvc = null;
    static volatile java.lang.reflect.Method iPedalM = null;
    static volatile Object iPedalSvc = null;
    static volatile java.lang.reflect.Method sccOnM = null;
    static volatile Object sccOnSvc = null;
    static volatile java.lang.reflect.Method sccSetM = null;
    static volatile Object sccSetSvc = null;
    static volatile java.lang.reflect.Method lfaOnM = null;
    static volatile Object lfaOnSvc = null;
    static volatile java.lang.reflect.Method holdM = null;
    static volatile Object holdSvc = null;
    static volatile long lastEvRangeMs = 0L;
    static volatile int cachedEvRangeKm = -1;

    private static void ensureEvAdasProbe() {
        if (evAdasProbeDone) {
            return;
        }
        evAdasProbeDone = true;
        String[] svcNames = {"tm_hscan_service", "com.hkmc.micom.hev", "com.hkmc.micom.cluster", "com.hkmc.micom.bcm"};
        for (int s = 0; s < svcNames.length; s++) {
            try {
                Object svc = w(svcNames[s]);
                if (svc == null) {
                    continue;
                }
                java.lang.reflect.Method[] ms = svc.getClass().getMethods();
                for (int i = 0; i < ms.length; i++) {
                    java.lang.reflect.Method mth = ms[i];
                    if (mth.getParameterTypes().length != 0 || mth.getDeclaringClass() == Object.class) {
                        continue;
                    }
                    String low = mth.getName().toLowerCase(java.util.Locale.US);
                    if (!(low.startsWith("get") || low.startsWith("is"))) {
                        continue;
                    }
                    if (regenLvM == null && (low.contains("regenlevel") || low.contains("regenstep") || low.contains("regenlv") || low.contains("recup"))) {
                        regenLvM = mth;
                        regenLvSvc = svc;
                    } else if (iPedalM == null && low.contains("ipedal")) {
                        iPedalM = mth;
                        iPedalSvc = svc;
                    } else if (sccSetM == null && (low.contains("sccset") || low.contains("cruiseset") || low.contains("sccspeed"))) {
                        sccSetM = mth;
                        sccSetSvc = svc;
                    } else if (sccOnM == null && (low.contains("sccstatus") || low.contains("sccmode") || low.contains("sccon") || low.contains("cruisestatus") || low.contains("cruiseon"))) {
                        sccOnM = mth;
                        sccOnSvc = svc;
                    } else if (lfaOnM == null && (low.contains("lfastatus") || low.contains("lfamode") || low.contains("lfaon") || low.contains("lkasstatus") || low.contains("lkason"))) {
                        lfaOnM = mth;
                        lfaOnSvc = svc;
                    } else if (holdM == null && (low.contains("autohold") || low.contains("avhstatus") || low.contains("avhmode"))) {
                        holdM = mth;
                        holdSvc = svc;
                    }
                }
            } catch (Throwable unused) {
            }
        }
    }

    private static int readIntSafe(java.lang.reflect.Method m, Object svc, int def) {
        if (m == null || svc == null) {
            return def;
        }
        try {
            Object v = m.invoke(svc, new Object[0]);
            if (v instanceof Boolean) {
                return ((Boolean) v).booleanValue() ? 1 : 0;
            }
            if (v instanceof Number) {
                return ((Number) v).intValue();
            }
        } catch (Throwable unused) {
        }
        return def;
    }

    static String xHud() {
        StringBuilder sb = new StringBuilder(512);
        try {
            J0.appendHudKv(sb);
        } catch (Throwable unused) {
        }
        long nowMono = System.currentTimeMillis();
        try {
            Object hscan = w("tm_hscan_service");
            if (hscan != null) {
                t(sb, "gear", hscan, "getGearPosition", new Object[0]);
                t(sb, "sas", hscan, "getSasAngleVal", new Object[0]);
                if (cachedEvRangeKm < 0 || (nowMono - lastEvRangeMs) >= 1500L) {
                    try {
                        Object rv = c(hscan, "ableDriveDistance", (byte) 0);
                        if (rv instanceof Number) {
                            int rk = ((Number) rv).intValue();
                            if (rk >= 0 && rk < 2000) {
                                cachedEvRangeKm = rk;
                            }
                        }
                    } catch (Throwable unused) {
                    }
                    lastEvRangeMs = nowMono;
                }
                if (cachedEvRangeKm >= 0) {
                    sb.append("evRangeKm=").append(cachedEvRangeKm).append('\n');
                }
            }
            ensureCanTurnProbe();
            ensureEvAdasProbe();
            String turnSig = "NONE";
            if (turnLeftM != null && turnLeftSvc != null && turnRightM != null && turnRightSvc != null) {
                boolean lOn = isOnSignal(turnLeftM.invoke(turnLeftSvc, new Object[0]));
                boolean rOn = isOnSignal(turnRightM.invoke(turnRightSvc, new Object[0]));
                if (lOn && rOn) {
                    turnSig = "HAZARD";
                } else if (lOn) {
                    turnSig = "LEFT";
                } else if (rOn) {
                    turnSig = "RIGHT";
                }
            } else if (turnCombinedM != null && turnCombinedSvc != null) {
                Object v = turnCombinedM.invoke(turnCombinedSvc, new Object[0]);
                if (v instanceof Number) {
                    int iv = ((Number) v).intValue();
                    if (iv == 1) {
                        turnSig = "LEFT";
                    } else if (iv == 2) {
                        turnSig = "RIGHT";
                    } else if (iv == 3) {
                        turnSig = "HAZARD";
                    }
                }
            }
            sb.append("turnSignal=").append(turnSig).append('\n');

            int rLv = readIntSafe(regenLvM, regenLvSvc, -1);
            if (rLv >= 0 && rLv <= 4) {
                sb.append("regenLv=").append(rLv == 4 ? 3 : rLv).append('\n');
                if (rLv == 4) {
                    sb.append("iPedal=1\n");
                }
            }
            int ip = readIntSafe(iPedalM, iPedalSvc, -1);
            if (ip >= 0) {
                sb.append("iPedal=").append(ip > 0 ? 1 : 0).append('\n');
            }
            int sccOn = readIntSafe(sccOnM, sccOnSvc, -1);
            if (sccOn >= 0) {
                sb.append("sccOn=").append(sccOn > 0 ? 1 : 0).append('\n');
            }
            int sccSet = readIntSafe(sccSetM, sccSetSvc, -1);
            if (sccSet >= 20 && sccSet <= 200) {
                sb.append("sccSet=").append(sccSet).append('\n');
            }
            int lfaOn = readIntSafe(lfaOnM, lfaOnSvc, -1);
            if (lfaOn >= 0) {
                sb.append("lfaOn=").append(lfaOn > 0 ? 1 : 0).append('\n');
            }
            int hold = readIntSafe(holdM, holdSvc, -1);
            if (hold >= 0) {
                sb.append("hold=").append(hold == 1 ? "ACTIVE" : (hold == 2 ? "STANDBY" : "OFF")).append('\n');
            }
        } catch (Throwable unused) {
        }
        long currentTimeMillis = System.currentTimeMillis();
        String str = I;
        String hudFields = cachedHudDumpFields;
        if (hudFields != null && hudFields.length() > 0) {
            sb.append(hudFields);
        }
        if ((str == null || currentTimeMillis - J >= 4000L) && !dumpRunning) {
            triggerAsyncDump();
        }
        return sb.toString();
    }

    static volatile boolean clusterSpdProbeDone = false;
    static volatile java.lang.reflect.Method clusterSpdM = null;
    static volatile Object clusterSpdSvc = null;
    static volatile String clusterSpdName = "";

    private static void ensureClusterSpeedProbe() {
        if (clusterSpdProbeDone) {
            return;
        }
        clusterSpdProbeDone = true;
        String[] svcNames = {"com.hkmc.micom.cluster", "tm_hscan_service"};
        String[] preferred = {
                "getclusterspeed", "getdisplayspeed", "getcludisspd", "getdisspd",
                "getvehiclespeed", "getcarspeed", "getspeed"
        };
        for (int s = 0; s < svcNames.length; s++) {
            try {
                Object svc = w(svcNames[s]);
                if (svc == null) {
                    continue;
                }
                java.lang.reflect.Method[] ms = svc.getClass().getMethods();
                java.lang.reflect.Method best = null;
                int bestRank = 999;
                for (int i = 0; i < ms.length; i++) {
                    java.lang.reflect.Method mth = ms[i];
                    if (mth.getParameterTypes().length != 0 || mth.getDeclaringClass() == Object.class) {
                        continue;
                    }
                    Class<?> rt = mth.getReturnType();
                    if (!rt.isPrimitive() && !Number.class.isAssignableFrom(rt)) {
                        continue;
                    }
                    if (rt == Boolean.TYPE || rt == Void.TYPE) {
                        continue;
                    }
                    String low = mth.getName().toLowerCase(java.util.Locale.US);
                    if (!(low.startsWith("get"))) {
                        continue;
                    }
                    if (low.contains("dist") || low.contains("limit") || low.contains("unit")
                            || low.contains("avg") || low.contains("max") || low.contains("gear")
                            || low.contains("warn") || low.contains("overspeed")) {
                        continue;
                    }
                    if (!(low.contains("speed") || low.contains("spd"))) {
                        continue;
                    }
                    int rank = 100;
                    for (int p = 0; p < preferred.length; p++) {
                        if (low.equals(preferred[p]) || low.contains(preferred[p])) {
                            rank = p;
                            break;
                        }
                    }
                    if (rank < bestRank) {
                        bestRank = rank;
                        best = mth;
                    }
                }
                if (best != null) {
                    clusterSpdM = best;
                    clusterSpdSvc = svc;
                    clusterSpdName = svcNames[s] + "." + best.getName();
                    return;
                }
            } catch (Throwable unused) {
            }
        }
    }

    static String xClusterSpeed() {
        try {
            ensureClusterSpeedProbe();
            if (clusterSpdM != null && clusterSpdSvc != null) {
                Object v = clusterSpdM.invoke(clusterSpdSvc, new Object[0]);
                if (v instanceof Number) {
                    float f = ((Number) v).floatValue();
                    if (!Float.isNaN(f) && f >= 0.0f && f <= 399.0f) {
                        return clusterSpdName + "=" + f;
                    }
                }
            }
        } catch (Throwable unused) {
        }
        return "none=-1";
    }

    private static String dumpBinderBounded(final String svcName, final int maxChars, long timeoutMs) {
        try {
            final IBinder iBinder = (IBinder) w(svcName);
            if (iBinder == null) {
                return null;
            }
            final ParcelFileDescriptor[] pipe = ParcelFileDescriptor.createPipe();
            final StringBuilder out = new StringBuilder(Math.min(maxChars, 2048));
            Thread writer = new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND);
                        iBinder.dump(pipe[1].getFileDescriptor(), new String[0]);
                    } catch (Throwable unused) {
                    } finally {
                        try {
                            pipe[1].close();
                        } catch (Throwable unused2) {
                        }
                    }
                }
            }, "evl-prb-w");
            writer.setDaemon(true);
            Thread reader = new Thread(new Runnable() {
                @Override
                public void run() {
                    BufferedReader br = null;
                    try {
                        br = new BufferedReader(new InputStreamReader(new ParcelFileDescriptor.AutoCloseInputStream(pipe[0]), "UTF-8"), 2048);
                        char[] buf = new char[1024];
                        int n;
                        while (out.length() < maxChars && (n = br.read(buf, 0, Math.min(buf.length, maxChars - out.length()))) > 0) {
                            synchronized (out) {
                                out.append(buf, 0, n);
                            }
                        }
                    } catch (Throwable unused) {
                    } finally {
                        if (br != null) {
                            try {
                                br.close();
                            } catch (Throwable unused2) {
                            }
                        } else {
                            try {
                                pipe[0].close();
                            } catch (Throwable unused2) {
                            }
                        }
                    }
                }
            }, "evl-prb-r");
            reader.setDaemon(true);
            writer.start();
            reader.start();
            try {
                reader.join(timeoutMs);
            } catch (InterruptedException ignored) {
            }
            if (reader.isAlive()) {
                try {
                    pipe[0].close();
                } catch (Throwable ignored) {
                }
                try {
                    pipe[1].close();
                } catch (Throwable ignored) {
                }
            }
            synchronized (out) {
                return out.toString();
            }
        } catch (Throwable unused) {
            return null;
        }
    }

    private static String formatCanKey(Object k) {
        if (k instanceof Number) {
            long v = ((Number) k).longValue();
            if (v >= 0L && v <= 0x1FFFFFFFL) {
                return String.format(java.util.Locale.US, "0x%03X", Long.valueOf(v));
            }
        }
        return String.valueOf(k);
    }

    private static boolean matchesCanFieldOrType(String lowName, String lowType) {
        String s = lowName + " " + lowType;
        return s.contains("can") || s.contains("hscan") || s.contains("mgr") || s.contains("manager")
                || s.contains("collect") || s.contains("frame") || s.contains("table")
                || s.contains("map") || s.contains("list") || s.contains("sig") || s.contains("data")
                || s.contains("lamp") || s.contains("turn") || s.contains("wiper")
                || s.contains("light") || s.contains("illum") || s.contains("cgw") || s.contains("bcm");
    }

    private static boolean matchesCanMethod(String low) {
        return low.contains("can") || low.contains("collect") || low.contains("raw")
                || low.contains("frame") || low.contains("sig") || low.contains("wiper")
                || low.contains("wash") || low.contains("light") || low.contains("illum")
                || low.contains("day") || low.contains("night") || low.contains("tail")
                || low.contains("head") || low.contains("beam") || low.contains("turn")
                || low.contains("blink") || low.contains("hazard");
    }

    private static boolean matchesProbeGetter(String low) {
        return low.contains("turn") || low.contains("blink") || low.contains("hazard")
                || low.contains("tsig") || low.contains("bcw") || low.contains("bsd")
                || low.contains("blind") || low.contains("lca") || low.contains("gear")
                || low.contains("sas") || low.contains("steer") || low.contains("rvc")
                || low.contains("cam") || low.contains("svm") || low.contains("avm")
                || low.contains("lamp") || low.contains("light") || low.contains("illum")
                || low.contains("day") || low.contains("night") || low.contains("tail")
                || low.contains("head") || low.contains("beam") || low.contains("wiper")
                || low.contains("wash") || low.contains("rain") || low.contains("speed")
                || low.contains("spd") || low.contains("vel") || low.contains("can")
                || low.contains("hscan") || low.contains("collect") || low.contains("id");
    }

    private static void appendCanCollectionSummary(StringBuilder sb, Object obj, int depth, IdentityHashMap<Object, Boolean> visited) {
        if (obj == null || depth > 2 || sb.length() > 20000) {
            return;
        }
        if (visited.containsKey(obj)) {
            return;
        }
        visited.put(obj, Boolean.TRUE);
        String indent = depth == 0 ? "  " : (depth == 1 ? "    " : "      ");

        if (obj instanceof Map) {
            Map<?, ?> m = (Map<?, ?>) obj;
            sb.append(indent).append("Map size=").append(m.size()).append(" keys=[");
            int cnt = 0;
            for (Object k : m.keySet()) {
                if (cnt >= 100) {
                    sb.append(", ...");
                    break;
                }
                if (cnt > 0) {
                    sb.append(", ");
                }
                sb.append(formatCanKey(k));
                cnt++;
            }
            sb.append("]\n");
            return;
        }
        if (obj instanceof android.util.SparseArray) {
            android.util.SparseArray<?> sa = (android.util.SparseArray<?>) obj;
            sb.append(indent).append("SparseArray size=").append(sa.size()).append(" keys=[");
            int lim = Math.min(sa.size(), 100);
            for (int i = 0; i < lim; i++) {
                if (i > 0) {
                    sb.append(", ");
                }
                sb.append(String.format(java.util.Locale.US, "0x%03X", Integer.valueOf(sa.keyAt(i))));
            }
            if (sa.size() > lim) {
                sb.append(", ...");
            }
            sb.append("]\n");
            return;
        }
        if (obj instanceof android.util.SparseIntArray) {
            android.util.SparseIntArray sia = (android.util.SparseIntArray) obj;
            sb.append(indent).append("SparseIntArray size=").append(sia.size()).append(" keys=[");
            int lim = Math.min(sia.size(), 100);
            for (int i = 0; i < lim; i++) {
                if (i > 0) {
                    sb.append(", ");
                }
                sb.append(String.format(java.util.Locale.US, "0x%03X", Integer.valueOf(sia.keyAt(i))));
            }
            if (sia.size() > lim) {
                sb.append(", ...");
            }
            sb.append("]\n");
            return;
        }
        if (obj instanceof android.util.SparseBooleanArray) {
            android.util.SparseBooleanArray sba = (android.util.SparseBooleanArray) obj;
            sb.append(indent).append("SparseBooleanArray size=").append(sba.size()).append(" keys=[");
            int lim = Math.min(sba.size(), 100);
            for (int i = 0; i < lim; i++) {
                if (i > 0) {
                    sb.append(", ");
                }
                sb.append(String.format(java.util.Locale.US, "0x%03X", Integer.valueOf(sba.keyAt(i))));
            }
            if (sba.size() > lim) {
                sb.append(", ...");
            }
            sb.append("]\n");
            return;
        }
        if (obj instanceof java.util.Collection) {
            java.util.Collection<?> col = (java.util.Collection<?>) obj;
            sb.append(indent).append("Collection size=").append(col.size()).append(" items=[");
            int cnt = 0;
            for (Object item : col) {
                if (cnt >= 60) {
                    sb.append(", ...");
                    break;
                }
                if (cnt > 0) {
                    sb.append(", ");
                }
                sb.append(formatCanKey(item));
                cnt++;
            }
            sb.append("]\n");
            return;
        }
        if (obj instanceof int[]) {
            int[] arr = (int[]) obj;
            sb.append(indent).append("int[] len=").append(arr.length).append(" vals=[");
            int lim = Math.min(arr.length, 80);
            for (int i = 0; i < lim; i++) {
                if (i > 0) {
                    sb.append(", ");
                }
                sb.append(String.format(java.util.Locale.US, "0x%03X", Integer.valueOf(arr[i])));
            }
            if (arr.length > lim) {
                sb.append(", ...");
            }
            sb.append("]\n");
            return;
        }

        if (depth >= 2) {
            return;
        }

        Class<?> cls = obj.getClass();
        while (cls != null && cls != Object.class && sb.length() <= 20000) {
            Field[] fields;
            try {
                fields = cls.getDeclaredFields();
            } catch (Throwable ignored) {
                break;
            }
            for (int i = 0; i < fields.length && sb.length() <= 20000; i++) {
                Field f = fields[i];
                if (Modifier.isStatic(f.getModifiers())) {
                    continue;
                }
                String fn = f.getName();
                String lowName = fn.toLowerCase(java.util.Locale.US);
                Class<?> ft = f.getType();
                String ftSimple = ft.getSimpleName();
                String lowType = ft.getName().toLowerCase(java.util.Locale.US);
                if (ft.isPrimitive()) {
                    if ((ft == Boolean.TYPE || ft == Integer.TYPE)
                            && (lowName.contains("can") || lowName.contains("collect") || lowName.contains("id")
                            || lowName.contains("lamp") || lowName.contains("turn") || lowName.contains("wiper")
                            || lowName.contains("light") || lowName.contains("illum"))) {
                        try {
                            f.setAccessible(true);
                            sb.append(indent).append(fn).append(" (").append(ftSimple).append(")=").append(String.valueOf(f.get(obj))).append('\n');
                        } catch (Throwable ignored) {
                        }
                    }
                    continue;
                }
                if (!matchesCanFieldOrType(lowName, lowType)) {
                    continue;
                }
                Object val;
                try {
                    f.setAccessible(true);
                    val = f.get(obj);
                } catch (Throwable ignored) {
                    continue;
                }
                if (val == null) {
                    continue;
                }
                sb.append(indent).append(fn).append(" (").append(val.getClass().getSimpleName()).append("):\n");
                if (val instanceof Map || val instanceof android.util.SparseArray
                        || val instanceof android.util.SparseIntArray || val instanceof android.util.SparseBooleanArray
                        || val instanceof java.util.Collection || val instanceof int[]) {
                    appendCanCollectionSummary(sb, val, depth + 1, visited);
                } else {
                    String valClsName = val.getClass().getName();
                    if (valClsName.startsWith("com.hkmc.") || lowName.contains("can") || lowName.contains("mgr") || lowName.contains("manager")) {
                        try {
                            Method[] subMs = val.getClass().getDeclaredMethods();
                            int shown = 0;
                            StringBuilder msb = new StringBuilder();
                            for (int m = 0; m < subMs.length && shown < 30; m++) {
                                if (Modifier.isPublic(subMs[m].getModifiers())) {
                                    if (shown > 0) {
                                        msb.append(", ");
                                    }
                                    msb.append(subMs[m].getName()).append('(').append(subMs[m].getParameterTypes().length).append(')');
                                    shown++;
                                }
                            }
                            if (shown > 0) {
                                sb.append(indent).append("  methods[").append(shown).append("]: ").append(msb.toString()).append('\n');
                            }
                        } catch (Throwable ignored) {
                        }
                        appendCanCollectionSummary(sb, val, depth + 1, visited);
                    }
                }
            }
            cls = cls.getSuperclass();
        }
    }

    private static void appendServiceDescriptor(StringBuilder sb, Object svc) {
        if (svc == null) {
            return;
        }
        sb.append("  class=").append(svc.getClass().getName());
        if (svc instanceof IBinder) {
            try {
                String desc = ((IBinder) svc).getInterfaceDescriptor();
                if (desc != null && desc.length() > 0) {
                    sb.append(" desc=").append(desc);
                }
            } catch (Throwable ignored) {
            }
        }
        sb.append('\n');
    }

    static String xCanProbe() {
        StringBuilder sb = new StringBuilder(2048);
        sb.append("[ServiceManager hscan/can/cam/svm/micom]\n");
        try {
            String[] svcs = (String[]) Class.forName("android.os.ServiceManager").getMethod("listServices", new Class[0]).invoke(null, new Object[0]);
            int matched = 0;
            if (svcs != null) {
                for (int i = 0; i < svcs.length && matched < 40; i++) {
                    String n = svcs[i];
                    if (n == null) {
                        continue;
                    }
                    String low = n.toLowerCase(java.util.Locale.US);
                    if (low.contains("hscan") || low.contains("can") || low.contains("mux")
                            || low.contains("cam") || low.contains("svm") || low.contains("avm")
                            || low.contains("rvc") || low.contains("bcm") || low.contains("micom")
                            || low.contains("light") || low.contains("illum") || low.contains("rearcam")) {
                        sb.append("  ").append(n).append('\n');
                        matched++;
                    }
                }
            }
            if (matched == 0) {
                sb.append("  (none)\n");
            }
        } catch (Throwable th) {
            sb.append("  err=").append(th.getClass().getSimpleName()).append('\n');
        }

        sb.append("[/dev nodes (hscan/can/video)]\n");
        try {
            java.io.File dev = new java.io.File("/dev");
            String[] names = dev.list();
            int matched = 0;
            if (names != null) {
                for (int i = 0; i < names.length; i++) {
                    String n = names[i];
                    String low = n.toLowerCase(java.util.Locale.US);
                    if (low.startsWith("video") || low.contains("hscan") || low.contains("can") || low.contains("mux")) {
                        java.io.File f = new java.io.File(dev, n);
                        sb.append("  /dev/").append(n).append(" r=").append(f.canRead() ? 1 : 0).append('\n');
                        matched++;
                    }
                }
            }
            if (matched == 0) {
                sb.append("  (none)\n");
            }
        } catch (Throwable th) {
            sb.append("  err=").append(th.getClass().getSimpleName()).append('\n');
        }

        sb.append("[media.rearcamera / media.camera]\n");
        String[] mediaTargets = {"media.rearcamera", "media.camera"};
        for (int i = 0; i < mediaTargets.length && sb.length() < 22000; i++) {
            String mn = mediaTargets[i];
            sb.append("  -- ").append(mn).append(" --\n");
            try {
                Object mSvc = w(mn);
                if (mSvc == null) {
                    sb.append("  (unavailable)\n");
                    continue;
                }
                appendServiceDescriptor(sb, mSvc);
                String dump = dumpBinderBounded(mn, 1400, 1500L);
                if (dump != null && dump.trim().length() > 0) {
                    sb.append(dump.trim()).append('\n');
                } else {
                    sb.append("  (no dump)\n");
                }
            } catch (Throwable th) {
                sb.append("  err=").append(th.getClass().getSimpleName()).append('\n');
            }
        }

        sb.append("[tm_hscan_service CanManager & CAN IDs]\n");
        try {
            Object hscanSvc = w("tm_hscan_service");
            if (hscanSvc == null) {
                sb.append("  (unavailable)\n");
            } else {
                appendServiceDescriptor(sb, hscanSvc);
                Method[] hms = hscanSvc.getClass().getMethods();
                int shown = 0;
                StringBuilder msb = new StringBuilder();
                for (int i = 0; i < hms.length && shown < 60; i++) {
                    Method mth = hms[i];
                    if (mth.getDeclaringClass() == Object.class) {
                        continue;
                    }
                    String low = mth.getName().toLowerCase(java.util.Locale.US);
                    if (matchesCanMethod(low)) {
                        if (shown > 0) {
                            msb.append(", ");
                        }
                        msb.append(mth.getName()).append('(').append(mth.getParameterTypes().length).append(')');
                        shown++;
                    }
                }
                if (shown > 0) {
                    sb.append("  methods[").append(shown).append("]: ").append(msb.toString()).append('\n');
                }
                appendCanCollectionSummary(sb, hscanSvc, 0, new IdentityHashMap<Object, Boolean>());
            }
        } catch (Throwable th) {
            sb.append("  err=").append(th.getClass().getSimpleName()).append('\n');
        }

        String[] targets = {
            "com.hkmc.micom.hscanmicomservice",
            "com.hkmc.micom.system",
            "com.hkmc.micom.cluster",
            "tm_hscan_service",
            "com.hkmc.micom.bcm",
            "com.hkmc.micom.datc"
        };
        for (int s = 0; s < targets.length && sb.length() < 23000; s++) {
            String svcName = targets[s];
            sb.append('[').append(svcName).append(" expanded]\n");
            try {
                Object svc = w(svcName);
                if (svc == null) {
                    sb.append("  (unavailable)\n");
                    continue;
                }
                appendServiceDescriptor(sb, svc);
                boolean deepList = "com.hkmc.micom.hscanmicomservice".equals(svcName)
                        || "com.hkmc.micom.system".equals(svcName);
                Method[] ms = svc.getClass().getMethods();
                int found = 0;
                for (int i = 0; i < ms.length && sb.length() < 23000; i++) {
                    Method mth = ms[i];
                    if (mth.getParameterTypes().length != 0 || mth.getDeclaringClass() == Object.class) {
                        continue;
                    }
                    String name = mth.getName();
                    String low = name.toLowerCase(java.util.Locale.US);
                    if (!(low.startsWith("get") || low.startsWith("is"))) {
                        continue;
                    }
                    if (matchesProbeGetter(low)) {
                        sb.append("  ").append(name).append('=');
                        try {
                            sb.append(String.valueOf(mth.invoke(svc, new Object[0])));
                        } catch (Throwable ex) {
                            sb.append("!").append(ex.getClass().getSimpleName());
                        }
                        sb.append('\n');
                        found++;
                    }
                }
                if (found == 0) {
                    sb.append("  (no matching getters)\n");
                }
                if (deepList) {
                    Method[] dms = svc.getClass().getDeclaredMethods();
                    int sigCount = 0;
                    StringBuilder sigSb = new StringBuilder();
                    for (int i = 0; i < dms.length && sigCount < 45; i++) {
                        Method mth = dms[i];
                        if (!Modifier.isPublic(mth.getModifiers())) {
                            continue;
                        }
                        if (sigCount > 0) {
                            sigSb.append(", ");
                        }
                        sigSb.append(mth.getName()).append('(').append(mth.getParameterTypes().length).append(')');
                        sigCount++;
                    }
                    if (sigCount > 0) {
                        sb.append("  declaredMethods[").append(sigCount).append("]: ").append(sigSb.toString()).append('\n');
                    } else if (svc.getClass().getName().contains("BinderProxy")) {
                        String dump = dumpBinderBounded(svcName, 1200, 1500L);
                        if (dump != null && dump.trim().length() > 0) {
                            sb.append("  dump:\n").append(dump.trim()).append('\n');
                        } else {
                            sb.append("  (BinderProxy, no dump)\n");
                        }
                    }
                }
            } catch (Throwable th) {
                sb.append("  err=").append(th.getClass().getSimpleName()).append('\n');
            }
        }
        if (sb.length() > 24000) {
            sb.setLength(24000);
            sb.append("\n[truncated]\n");
        }
        return sb.toString();
    }

    static String xFast() throws Exception {
        StringBuilder sb = new StringBuilder();
        Object w2 = w("tm_hscan_service");
        if (w2 != null) {
            t(sb, "sas", w2, "getSasAngleVal", new Object[0]);
            t(sb, "pedal", w2, "getAccelPdlVal", new Object[0]);
            t(sb, "brake", w2, "getCylPrsrVal", new Object[0]);
            t(sb, "longg", w2, "getLongAccelVal", new Object[0]);
            t(sb, "gear", w2, "getGearPosition", new Object[0]);
        }
        try {
            IBinder modeSvc = (IBinder) w("com.hkmc.micom.mode");
            if (modeSvc != null) {
                android.os.Parcel d2 = android.os.Parcel.obtain();
                android.os.Parcel r2 = android.os.Parcel.obtain();
                try {
                    String desc = modeSvc.getInterfaceDescriptor();
                    if (desc != null && desc.length() > 0) {
                        d2.writeInterfaceToken(desc);
                    }
                    if (modeSvc.transact(29, d2, r2, 0)) {
                        r2.readException();
                        sb.append("rearCam=").append(r2.readInt()).append('\n');
                    }
                } finally {
                    d2.recycle();
                    r2.recycle();
                }
            }
        } catch (Throwable ignored) {
        }
        return sb.toString();
    }

    static String y(String str, String str2) {
        return ("Warning Zone".equals(str) && str2 != null && str2.trim().startsWith("RAILWAY CROSSING")) ? "SPEED BUMP" : str2;
    }

    static void z(StringBuilder sb, Object obj) {
        String str;
        Object l2 = l(obj, Q);
        if ((l2 instanceof Number) || (l2 instanceof Boolean)) {
            sb.append("wheelHeat=");
            sb.append(l2 instanceof Boolean ? ((Boolean) l2).booleanValue() ? c : 0 : ((Number) l2).intValue());
            sb.append('\n');
        } else {
            sb.append("wheelHeatMiss=");
            sb.append(obj.getClass().getName());
            if (l2 != null) {
                str = "/" + l2.getClass().getName();
            } else {
                str = "";
            }
            sb.append(str);
            sb.append('\n');
        }
        Object l3 = l(obj, O);
        if (l3 instanceof Number) {
            sb.append("rearDefog=");
            sb.append(((Number) l3).intValue());
            sb.append('\n');
        } else if (l3 instanceof Boolean) {
            sb.append("rearDefog=");
            sb.append(((Boolean) l3).booleanValue() ? 1 : 0);
            sb.append('\n');
        }
    }

    public void appLoaded(ModContext modContext, LoadedApp loadedApp) {
        if ("com.google.android.projection.sink".equals(loadedApp.packageName)) {
            try {
                G0.d(loadedApp.context, loadedApp.classLoader);
                modContext.log("vehicle: AA reconnect on setting change ready");
            } catch (Throwable th) {
                modContext.error("vehicle: AA reconnect", th);
            }
            try {
                C0012g.b(loadedApp.context, loadedApp.classLoader);
                modContext.log("vehicle: Android Auto media keys ready");
                return;
            } catch (Throwable th2) {
                modContext.error("vehicle: Android Auto media keys", th2);
                return;
            }
        }
        if ("com.android.bluetooth".equals(loadedApp.packageName)) {
            try {
                C0032q.f();
                modContext.log("vehicle: Bluetooth device data guard ready");
            } catch (Throwable th3) {
                modContext.error("vehicle: Bluetooth device data guard", th3);
            }
            try {
                C0022l.d(loadedApp.classLoader);
                modContext.log("vehicle: Bluetooth auto transform guard ready");
            } catch (Throwable th4) {
                modContext.error("vehicle: Bluetooth auto transform guard", th4);
            }
            try {
                C0038v.b(loadedApp.classLoader);
                modContext.log("vehicle: Bluetooth phone retry after boot ready");
                return;
            } catch (Throwable th5) {
                modContext.error("vehicle: Bluetooth phone retry", th5);
                return;
            }
        }
        if ("com.android.btsettings".equals(loadedApp.packageName)) {
            try {
                C0028o.a(loadedApp.classLoader);
                modContext.log("vehicle: Bluetooth connected notice guard ready");
                return;
            } catch (Throwable th6) {
                modContext.error("vehicle: Bluetooth connected notice guard", th6);
                return;
            }
        }
        if ("com.hkmc.bluetooth".equals(loadedApp.packageName)) {
            try {
                C0025m0.a(loadedApp.classLoader);
                modContext.log("vehicle: phonebook popup crash guard ready");
                return;
            } catch (Throwable th7) {
                modContext.error("vehicle: phonebook popup crash guard", th7);
                return;
            }
        }
        if ("com.mobis.voicehandler".equals(loadedApp.packageName)) {
            try {
                R0.a(loadedApp.context, loadedApp.classLoader);
                modContext.log("vehicle: voice CS launcher ready");
                return;
            } catch (Throwable th8) {
                modContext.error("vehicle: voice CS launcher", th8);
                return;
            }
        }
        if ("com.daudio.app.phoneprojection".equals(loadedApp.packageName)) {
            try {
                U.d();
                modContext.log("vehicle: CarPlay notice skip ready");
            } catch (Throwable th9) {
                modContext.error("vehicle: CarPlay notice skip", th9);
            }
            try {
                t0.c(loadedApp.context, loadedApp.classLoader);
                modContext.log("vehicle: phone switch ready");
                return;
            } catch (Throwable th10) {
                modContext.error("vehicle: phone switch", th10);
                return;
            }
        }
        if (!"com.daudio.app.dipo".equals(loadedApp.packageName)) {
            if ("com.mobis.splitscreen.right".equals(loadedApp.packageName)) {
                try {
                    C0013g0.c(loadedApp.context);
                } catch (Throwable th11) {
                    modContext.error("vehicle: full screen", th11);
                }
                try {
                    C0021k0.f(loadedApp.context, loadedApp.classLoader);
                    modContext.log("vehicle: now playing from the split-screen panel");
                    return;
                } catch (Throwable th12) {
                    modContext.error("vehicle: now playing", th12);
                    return;
                }
            }
            return;
        }
        try {
            casper.ev.open.vehicle.Q.b(loadedApp.context, loadedApp.classLoader);
            modContext.log("vehicle: CarPlay media keys ready");
        } catch (Throwable th13) {
            modContext.error("vehicle: CarPlay media keys", th13);
        }
        try {
            casper.ev.open.vehicle.J.c(loadedApp.context, loadedApp.classLoader);
            modContext.log("vehicle: CarPlay reconnect on setting change ready");
        } catch (Throwable th14) {
            modContext.error("vehicle: CarPlay reconnect", th14);
        }
        try {
            casper.ev.open.vehicle.W.b(loadedApp.context);
            modContext.log("vehicle: CarPlay last audio keeper ready");
        } catch (Throwable th15) {
            modContext.error("vehicle: CarPlay music resume", th15);
        }
        try {
            casper.ev.open.vehicle.A.a(loadedApp.classLoader);
            modContext.log("vehicle: CarPlay music after reconnect ready");
        } catch (Throwable th16) {
            modContext.error("vehicle: CarPlay music after reconnect", th16);
        }
    }

    public void zygoteInit(ModContext modContext) {
        t = modContext;
        try {
            N0.a();
        } catch (Throwable th) {
            modContext.error("vehicle: usb vbus", th);
        }
        modContext.hook((ClassLoader) null, "framework.hkmc_loader.automotive_service", new Z(this));
    }
}
