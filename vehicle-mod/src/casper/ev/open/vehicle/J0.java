package casper.ev.open.vehicle;

import android.os.Binder;
import android.os.SystemClock;
import android.util.Log;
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
    static final String[] d = {"updateNavigation", "updateTP", "updateTBTSubInfo", "updateNaviWarnDist", "requestBTClearTP", "updateLaneInfo"};
    static final Map<Integer, String> h = new HashMap();
    static volatile String hudTbtDir = "NONE";
    static volatile int hudTbtDistM = 0;
    static volatile long hudTbtMs = 0L;
    static volatile String hudNextDir = "NONE";
    static volatile int hudNextDistM = 0;
    static volatile String hudThirdDir = "NONE";
    static volatile int hudThirdDistM = 0;
    static volatile int hudCamDistM = 0;
    static volatile int hudCamLimit = 0;
    static volatile boolean hudCamSection = false;
    static volatile long hudCamMs = 0L;
    static volatile String hudLanesJson = "";
    static volatile long hudLanesMs = 0L;
    static volatile int hudLanesDistM = -1;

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

    static String decodeClusterLaneDir(int code) {
        switch (code) {
            case 1:
                return "STRAIGHT";
            case 2:
                return "SLIGHT_RIGHT";
            case 3:
            case 4:
                return "RIGHT";
            case 5:
                return "UTURN";
            case 6:
            case 7:
                return "LEFT";
            case 8:
                return "SLIGHT_LEFT";
            default:
                return null;
        }
    }

    public static String decodeClusterLaneFrame(byte[] frame) {
        if (frame == null || frame.length < 43 || frame[0] != (byte) 0xF1) {
            return "";
        }
        int count = frame[1] & 0xFF;
        if (count <= 0 || count > 8) {
            return "";
        }
        StringBuilder out = new StringBuilder(128);
        int validLanes = 0;
        for (int i = 0; i < count; i++) {
            int recCode = frame[3 + i] & 0xFF;
            int d0 = frame[19 + (i * 3)] & 0xFF;
            int d1 = frame[19 + (i * 3) + 1] & 0xFF;
            int d2 = frame[19 + (i * 3) + 2] & 0xFF;
            boolean rec = recCode != 0;
            int[] codes = {recCode, d0, d1, d2};
            String[] dirs = new String[4];
            int dirCount = 0;
            for (int c = 0; c < codes.length && dirCount < 4; c++) {
                if (codes[c] <= 0) {
                    continue;
                }
                String mapped = decodeClusterLaneDir(codes[c]);
                if (mapped == null) {
                    continue;
                }
                boolean dup = false;
                for (int k = 0; k < dirCount; k++) {
                    if (mapped.equals(dirs[k])) {
                        dup = true;
                        break;
                    }
                }
                if (!dup) {
                    dirs[dirCount++] = mapped;
                }
            }
            if (dirCount > 0) {
                if (validLanes == 0) {
                    out.append('[');
                } else {
                    out.append(',');
                }
                out.append("{\"dirs\":[");
                for (int k = 0; k < dirCount; k++) {
                    if (k > 0) {
                        out.append(',');
                    }
                    out.append('"').append(dirs[k]).append('"');
                }
                out.append("],\"rec\":").append(rec).append('}');
                validLanes++;
            }
        }
        if (validLanes == 0) {
            return "";
        }
        out.append(']');
        return out.toString();
    }

    static String mapClusterDisplayType(int displayType) {
        if (displayType == 0 || displayType == 8) {
            return "NONE";
        }
        if (displayType == 3 || displayType == 113 || displayType == 114) {
            return "DEST";
        }
        if (displayType == 32
                || (displayType >= 96 && displayType <= 107)
                || (displayType >= 192 && displayType <= 202)) {
            return "ROUNDABOUT";
        }
        switch (displayType) {
            case 17:
            case 66:
            case 161:
            case 164:
            case 173:
                return "SLIGHT_RIGHT";
            case 18:
            case 71:
            case 162:
            case 165:
            case 174:
                return "SLIGHT_LEFT";
            case 31:
            case 72:
                return "UTURN_LEFT";
            case 44:
            case 46:
            case 64:
            case 65:
            case 160:
            case 163:
            case 178:
                return "STRAIGHT";
            case 67:
                return "RIGHT";
            case 68:
                return "SHARP_RIGHT";
            case 69:
                return "SHARP_LEFT";
            case 70:
                return "LEFT";
            case 73:
                return "UTURN_RIGHT";
            default:
                return null;
        }
    }

    static int convertDistToMeters(double dist, int unit) {
        if (dist <= 0.0 || Double.isNaN(dist) || Double.isInfinite(dist)) {
            return 0;
        }
        double meters;
        switch (unit) {
            case 1:
                meters = dist * 1000.0;
                break;
            case 2:
                meters = dist * 1609.0;
                break;
            case 3:
                meters = dist * 0.3048;
                break;
            case 4:
                meters = dist * 0.9144;
                break;
            default:
                meters = dist;
                break;
        }
        return (int) Math.max(0L, Math.min(999999L, Math.round(meters)));
    }

    static void captureHud(String methodName, Object[] args) {
        if (methodName == null) {
            return;
        }
        if (methodName.startsWith("updateNaviWarnDist")) {
            captureWarnDist(args);
            return;
        }
        String caller = a();
        if (caller != null && caller.indexOf("com.google.android.projection.sink") >= 0) {
            return;
        }
        if (methodName.startsWith("requestBTClearTP")) {
            hudTbtDir = "NONE";
            hudTbtDistM = 0;
            hudTbtMs = 0L;
            hudNextDir = "NONE";
            hudNextDistM = 0;
            hudThirdDir = "NONE";
            hudThirdDistM = 0;
            hudLanesJson = "";
            hudLanesMs = 0L;
            hudLanesDistM = -1;
        } else if (methodName.startsWith("updateLaneInfo")) {
            captureLaneInfo(args);
        } else if (methodName.startsWith("updateTPTurnList")) {
            captureTurnList(args);
        } else if (methodName.startsWith("updateTBTSubInfo2C")) {
            captureSubInfo2C(args);
        } else if (methodName.equals("updateTBTInfo")
                || methodName.startsWith("updateTBTInfo")
                || methodName.equals("updateNavigationInfo")
                || methodName.equals("updateNavigation")) {
            captureNavTbt(methodName, args);
        }
    }

    static void captureLaneInfo(Object[] args) {
        if (args == null || args.length == 0) {
            return;
        }
        byte[] frame = null;
        for (int i = 0; i < args.length; i++) {
            Object arg = args[i];
            if (arg instanceof byte[]) {
                frame = (byte[]) arg;
                break;
            }
        }
        if (frame == null) {
            for (int i = 0; i < args.length && frame == null; i++) {
                Object arg = args[i];
                if (arg == null || arg instanceof Number || arg instanceof String || arg instanceof Boolean) {
                    continue;
                }
                for (Class<?> cls = arg.getClass(); cls != null && cls != Object.class && frame == null; cls = cls.getSuperclass()) {
                    for (Field field : cls.getDeclaredFields()) {
                        if (Modifier.isStatic(field.getModifiers()) || field.getType() != byte[].class) {
                            continue;
                        }
                        try {
                            field.setAccessible(true);
                            byte[] candidate = (byte[]) field.get(arg);
                            if (candidate != null && candidate.length >= 43 && candidate[0] == (byte) 0xF1) {
                                frame = candidate;
                                break;
                            }
                        } catch (Throwable unused) {
                        }
                    }
                }
            }
        }
        if (frame == null) {
            return;
        }
        int laneDistM = -1;
        for (int i = 0; i < args.length; i++) {
            Object arg = args[i];
            if (arg == null || arg instanceof byte[]) {
                continue;
            }
            if (arg instanceof Number) {
                int v = (int) Math.round(((Number) arg).doubleValue());
                if (v > 8 && v <= 5000) {
                    laneDistM = v;
                    break;
                }
            } else if (!(arg instanceof String) && !(arg instanceof Boolean)) {
                Object dObj = readNamedField(arg, new String[]{"lanedist", "distance", "dist", "remain"});
                if (dObj instanceof Number) {
                    int dv = (int) Math.round(((Number) dObj).doubleValue());
                    if (dv >= 1 && dv <= 5000) {
                        laneDistM = dv;
                        break;
                    }
                }
            }
        }
        String json = decodeClusterLaneFrame(frame);
        long now = SystemClock.elapsedRealtime();
        boolean changed = !json.equals(hudLanesJson);
        hudLanesJson = json;
        hudLanesMs = json.length() > 0 ? now : 0L;
        hudLanesDistM = json.length() > 0 ? laneDistM : -1;
        if (changed && json.length() > 0) {
            try {
                Log.i("CasperHUD-Stock", "Stock lane guidance: " + json);
            } catch (Throwable unused) {
            }
        }
    }

    static Object readNamedField(Object obj, String[] names) {
        if (obj == null) {
            return null;
        }
        for (Class<?> cls = obj.getClass(); cls != null && cls != Object.class; cls = cls.getSuperclass()) {
            for (Field field : cls.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                String fn = field.getName().toLowerCase(Locale.US);
                for (int i = 0; i < names.length; i++) {
                    if (fn.equals(names[i]) || fn.contains(names[i])) {
                        try {
                            field.setAccessible(true);
                            return field.get(obj);
                        } catch (Throwable unused) {
                        }
                    }
                }
            }
        }
        return null;
    }

    static void captureNavTbt(String methodName, Object[] args) {
        if (args == null || args.length == 0) {
            return;
        }
        int displayType = -1;
        double distVal = -1.0;
        int unitVal = -1;
        boolean validatedSig = false;
        if (args[0] instanceof Number) {
            // Require full Hyundai cluster TBT primitive signature (displayType, ..., dist, ..., unit)
            // to prevent non-TBT updateNavigation* calls (e.g., speed limit 40/50/60) from hitting 32..63 -> ROUNDABOUT.
            if (args.length >= 7 && args[3] instanceof Number && args[6] instanceof Number) {
                displayType = ((Number) args[0]).intValue();
                distVal = ((Number) args[3]).doubleValue();
                unitVal = ((Number) args[6]).intValue();
                if (unitVal == 0 || unitVal == 1 || unitVal == 2 || unitVal == 3 || unitVal == 4 || unitVal == 15) {
                    validatedSig = true;
                }
            }
        } else {
            Object obj = args[0];
            if (obj != null && !(obj instanceof String) && !(obj instanceof Boolean) && !(obj instanceof byte[])) {
                Object tObj = readNamedField(obj, new String[]{"displaytype", "tbttype"});
                Object dObj = readNamedField(obj, new String[]{"tbtdistance", "distance", "dist"});
                Object uObj = readNamedField(obj, new String[]{"distunit", "unit"});
                if (tObj instanceof Number && dObj instanceof Number) {
                    displayType = ((Number) tObj).intValue();
                    distVal = ((Number) dObj).doubleValue();
                    unitVal = (uObj instanceof Number) ? ((Number) uObj).intValue() : 0;
                    validatedSig = true;
                }
            }
        }
        if (!validatedSig || displayType < 0) {
            return;
        }
        // Cluster clear / inactive guidance signals (displayType=0/8, unit=15, or negative distance)
        if (displayType == 0 || displayType == 8 || unitVal == 15 || distVal < 0.0) {
            hudTbtDir = "NONE";
            hudTbtDistM = 0;
            hudTbtMs = 0L;
            hudNextDir = "NONE";
            hudNextDistM = 0;
            hudThirdDir = "NONE";
            hudThirdDistM = 0;
            return;
        }
        String mapped = mapClusterDisplayType(displayType);
        if (mapped == null) {
            return;
        }
        // Guard against stray Free Drive noise (e.g. updateNavigation* with dist == 0)
        if (distVal <= 0.0 && !"DEST".equals(mapped) && methodName != null && methodName.startsWith("updateNavigation")) {
            return;
        }
        // Guard against stray roundabout displayType in Free Drive when dist == 0
        if ("ROUNDABOUT".equals(mapped) && distVal <= 0.0) {
            return;
        }
        long now = SystemClock.elapsedRealtime();
        if ("NONE".equals(mapped)) {
            hudTbtDir = "NONE";
            hudTbtDistM = 0;
            hudTbtMs = 0L;
            hudNextDir = "NONE";
            hudNextDistM = 0;
            hudThirdDir = "NONE";
            hudThirdDistM = 0;
            return;
        }
        hudTbtDir = mapped;
        hudTbtDistM = convertDistToMeters(distVal, unitVal);
        hudTbtMs = now;
    }

    static void captureWarnDist(Object[] args) {
        if (args == null || args.length == 0) {
            return;
        }
        int distM = -1;
        int limit = -1;
        boolean section = false;
        boolean hasSection = false;
        if (args[0] instanceof Number) {
            distM = Math.max(0, ((Number) args[0]).intValue());
            if (args.length >= 2 && args[1] instanceof Number) {
                int v1 = ((Number) args[1]).intValue();
                if (v1 >= 20 && v1 <= 150) {
                    limit = v1;
                }
            }
            if (args.length >= 3 && args[2] instanceof Boolean) {
                section = ((Boolean) args[2]).booleanValue();
                hasSection = true;
            }
        } else {
            Object obj = args[0];
            if (obj != null && !(obj instanceof String) && !(obj instanceof Boolean) && !(obj instanceof byte[])) {
                Object dObj = readNamedField(obj, new String[]{"warndist", "distance", "dist"});
                if (dObj instanceof Number) {
                    distM = Math.max(0, ((Number) dObj).intValue());
                }
                Object lObj = readNamedField(obj, new String[]{"speedlimit", "limit"});
                if (lObj instanceof Number) {
                    int lv = ((Number) lObj).intValue();
                    if (lv >= 20 && lv <= 150) {
                        limit = lv;
                    }
                }
                Object sObj = readNamedField(obj, new String[]{"issection", "section"});
                if (sObj instanceof Boolean) {
                    section = ((Boolean) sObj).booleanValue();
                    hasSection = true;
                } else if (sObj instanceof Number) {
                    section = ((Number) sObj).intValue() != 0;
                    hasSection = true;
                }
            }
        }
        if (distM < 0 && limit < 0 && !hasSection) {
            return;
        }
        if (distM >= 0) {
            hudCamDistM = distM;
        }
        if (limit > 0) {
            hudCamLimit = limit;
        }
        if (hasSection) {
            hudCamSection = section;
        }
        hudCamMs = SystemClock.elapsedRealtime();
    }

    static void captureTurnList(Object[] args) {
        if (args == null || args.length == 0 || args[0] == null) {
            return;
        }
        if (args[0] instanceof byte[]) {
            byte[] b = (byte[]) args[0];
            if (b.length >= 2 && b[0] == (byte) 0xF2) {
                int cnt = b[1] & 0xFF;
                if (cnt == 0) {
                    hudNextDir = "NONE";
                    hudNextDistM = 0;
                    hudThirdDir = "NONE";
                    hudThirdDistM = 0;
                } else if (cnt == 1) {
                    hudNextDir = "NONE";
                    hudThirdDir = "NONE";
                } else if (!"NONE".equals(hudTbtDir)) {
                    String n = (b.length >= 4) ? mapClusterDisplayType(b[3] & 0xFF) : null;
                    hudNextDir = n != null ? n : "NONE";
                    if (cnt >= 3 && b.length >= 5) {
                        String t = mapClusterDisplayType(b[4] & 0xFF);
                        hudThirdDir = t != null ? t : "NONE";
                    } else {
                        hudThirdDir = "NONE";
                    }
                }
            }
            return;
        }
        if (args[0].getClass().isArray()) {
            int len = Array.getLength(args[0]);
            if (len >= 1) {
                Object o0 = Array.get(args[0], 0);
                String d0 = extractTurnObjDir(o0);
                hudNextDir = d0 != null ? d0 : "NONE";
                int m0 = extractTurnObjDistM(o0);
                if (m0 >= 0) {
                    hudNextDistM = m0;
                }
            } else {
                hudNextDir = "NONE";
                hudNextDistM = 0;
            }
            if (len >= 2) {
                Object o1 = Array.get(args[0], 1);
                String d1 = extractTurnObjDir(o1);
                hudThirdDir = d1 != null ? d1 : "NONE";
                int m1 = extractTurnObjDistM(o1);
                if (m1 >= 0) {
                    hudThirdDistM = m1;
                }
            } else {
                hudThirdDir = "NONE";
                hudThirdDistM = 0;
            }
        }
    }

    private static String extractTurnObjDir(Object obj) {
        if (obj == null) {
            return null;
        }
        Object tObj = readNamedField(obj, new String[]{"displaytype", "tbttype", "type"});
        if (tObj instanceof Number) {
            return mapClusterDisplayType(((Number) tObj).intValue());
        }
        return null;
    }

    private static int extractTurnObjDistM(Object obj) {
        if (obj == null) {
            return -1;
        }
        Object dObj = readNamedField(obj, new String[]{"distance", "dist"});
        if (!(dObj instanceof Number)) {
            return -1;
        }
        double distVal = ((Number) dObj).doubleValue();
        int unitVal = 0;
        Object uObj = readNamedField(obj, new String[]{"distunit", "unit"});
        if (uObj instanceof Number) {
            unitVal = ((Number) uObj).intValue();
        }
        return distVal >= 0.0 ? convertDistToMeters(distVal, unitVal) : -1;
    }

    static void captureSubInfo2C(Object[] args) {
        if (args == null || args.length < 9) {
            return;
        }
        if (args[3] instanceof Number && args[4] instanceof Number && args[5] instanceof Number) {
            int u2 = ((Number) args[3]).intValue();
            int t2 = ((Number) args[4]).intValue();
            int i2 = ((Number) args[5]).intValue();
            if (i2 != 65535 && u2 >= 0 && u2 <= 4) {
                hudNextDistM = convertDistToMeters(i2 + (t2 / 10.0), u2);
            } else {
                hudNextDistM = 0;
            }
        }
        if (args[6] instanceof Number && args[7] instanceof Number && args[8] instanceof Number) {
            int u3 = ((Number) args[6]).intValue();
            int t3 = ((Number) args[7]).intValue();
            int i3 = ((Number) args[8]).intValue();
            if (i3 != 65535 && u3 >= 0 && u3 <= 4) {
                hudThirdDistM = convertDistToMeters(i3 + (t3 / 10.0), u3);
            } else {
                hudThirdDistM = 0;
            }
        }
    }

    static void appendHudKv(StringBuilder sb) {
        long now = SystemClock.elapsedRealtime();
        long tbtMs = hudTbtMs;
        long camMs = hudCamMs;
        long laneMs = hudLanesMs;
        String lanes = hudLanesJson;
        sb.append("tbtDir=").append(hudTbtDir != null ? hudTbtDir : "NONE").append('\n');
        sb.append("tbtDistM=").append(hudTbtDistM).append('\n');
        sb.append("nextDir=").append(hudNextDir != null ? hudNextDir : "NONE").append('\n');
        sb.append("nextDistM=").append(hudNextDistM).append('\n');
        sb.append("thirdDir=").append(hudThirdDir != null ? hudThirdDir : "NONE").append('\n');
        sb.append("thirdDistM=").append(hudThirdDistM).append('\n');
        sb.append("tbtAgeMs=").append(tbtMs > 0L ? Math.max(0L, now - tbtMs) : -1L).append('\n');
        sb.append("camDistM=").append(hudCamDistM).append('\n');
        sb.append("camLimit=").append(hudCamLimit).append('\n');
        sb.append("camSection=").append(hudCamSection ? 1 : 0).append('\n');
        sb.append("camAgeMs=").append(camMs > 0L ? Math.max(0L, now - camMs) : -1L).append('\n');
        sb.append("lanesJson=").append(lanes != null ? lanes : "").append('\n');
        sb.append("lanesAgeMs=").append(laneMs > 0L ? Math.max(0L, now - laneMs) : -1L).append('\n');
        sb.append("lanesDistM=").append(hudLanesDistM).append('\n');
    }
}
