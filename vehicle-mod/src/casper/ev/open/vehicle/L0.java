package casper.ev.open.vehicle;

import android.os.IBinder;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.lang.reflect.Array;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* loaded from: classes.dex */
final class L0 {
    static boolean a = false;
    static float b = -1.0f;
    static float c = -1.0f;
    static long d = -1;
    static long e = -1;
    static long f = -1;
    static long g = 0;
    static long h = 0;
    static String i = "";
    static float j = -1.0f;
    static float k = -1.0f;
    static float l = -1.0f;
    static float m = -1.0f;
    static boolean n = false;
    static long[] o = null;
    static long[] p = null;
    static int q = -1;
    static int r = -1;
    static boolean s;
    static final File t = new File("/data/system/casper-ev-open-trip.txt");

    private L0() {
    }

    /* JADX WARN: Code restructure failed: missing block: B:10:0x0027, code lost:
    
        if (r1.length() >= 102) goto L11;
     */
    /* JADX WARN: Code restructure failed: missing block: B:11:0x0029, code lost:
    
        return false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:13:0x002a, code lost:
    
        r2 = r1.length() / 2;
        r3 = new byte[r2];
        r4 = 0;
     */
    /* JADX WARN: Code restructure failed: missing block: B:14:0x0033, code lost:
    
        if (r4 >= r2) goto L30;
     */
    /* JADX WARN: Code restructure failed: missing block: B:15:0x0035, code lost:
    
        r5 = r4 * 2;
        r3[r4] = (byte) java.lang.Integer.parseInt(r1.substring(r5, r5 + 2), 16);
        r4 = r4 + 1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:17:0x0049, code lost:
    
        r1 = m(r3, 43) / 10.0f;
        r3 = m(r3, 47) / 10.0f;
     */
    /* JADX WARN: Code restructure failed: missing block: B:18:0x005e, code lost:
    
        if (r1 <= 0.0f) goto L24;
     */
    /* JADX WARN: Code restructure failed: missing block: B:20:0x0062, code lost:
    
        if (r3 > 0.0f) goto L19;
     */
    /* JADX WARN: Code restructure failed: missing block: B:22:0x0065, code lost:
    
        if (r7 == false) goto L21;
     */
    /* JADX WARN: Code restructure failed: missing block: B:23:0x0067, code lost:
    
        casper.ev.open.vehicle.L0.j = r1;
        casper.ev.open.vehicle.L0.k = r3;
     */
    /* JADX WARN: Code restructure failed: missing block: B:24:0x006b, code lost:
    
        casper.ev.open.vehicle.L0.l = r1;
        casper.ev.open.vehicle.L0.m = r3;
     */
    /* JADX WARN: Code restructure failed: missing block: B:25:0x006f, code lost:
    
        return true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:9:0x001c, code lost:
    
        r1 = r4.substring(5);
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    static boolean a(boolean z) {
        try {
            for (String str : Entry.b().split("\n")) {
                if (str.startsWith("0101=")) {
                    String hex = str.substring(5);
                    if (hex.length() < 102) {
                        return false;
                    }
                    int len = hex.length() / 2;
                    byte[] raw = new byte[len];
                    for (int idx = 0; idx < len; idx++) {
                        int off = idx * 2;
                        raw[idx] = (byte) Integer.parseInt(hex.substring(off, off + 2), 16);
                    }
                    float chg = m(raw, 43) / 10.0f;
                    float dis = m(raw, 47) / 10.0f;
                    if (chg <= 0.0f || dis <= 0.0f) {
                        return false;
                    }
                    if (z) {
                        j = chg;
                        k = dis;
                    }
                    l = chg;
                    m = dis;
                    return true;
                }
            }
        } catch (Throwable unused) {
        }
        return false;
    }

    static long[] b() {
        Object c2;
        int i2;
        try {
            Object w = Entry.w("com.hkmc.micom.hev");
            if (w != null && (c2 = Entry.c(w, "getDrivingHistory", new Object[0])) != null && Array.getLength(c2) >= 4) {
                long[] jArr = new long[5];
                for (i2 = 0; i2 < 4; i2++) {
                    long longValue = ((Number) Array.get(c2, i2)).longValue();
                    if (longValue < 0 || longValue >= 65535) {
                        return null;
                    }
                    jArr[i2] = longValue;
                }
                jArr[4] = -1;
                try {
                    Object c3 = Entry.c(w, "getCO2Rdc", new Object[0]);
                    if (c3 != null && Array.getLength(c3) >= 4) {
                        long longValue2 = ((Number) Array.get(c3, 3)).longValue();
                        if (longValue2 >= 0 && longValue2 < 65535) {
                            jArr[4] = longValue2;
                        }
                    }
                } catch (Throwable unused) {
                }
                return jArr;
            }
        } catch (Throwable unused2) {
        }
        return null;
    }

    static String c(Object obj, String str) {
        try {
            Object c2 = Entry.c(obj, str, new Object[0]);
            int length = Array.getLength(c2);
            StringBuilder sb = new StringBuilder();
            for (int i2 = 0; i2 < length; i2++) {
                if (i2 > 0) {
                    sb.append(',');
                }
                sb.append(Array.get(c2, i2));
            }
            return sb.toString();
        } catch (Throwable unused) {
            return "";
        }
    }

    static String d(long[] jArr) {
        if (jArr == null) {
            return "-";
        }
        StringBuilder sb = new StringBuilder();
        for (int i2 = 0; i2 < jArr.length; i2++) {
            if (i2 > 0) {
                sb.append(',');
            }
            sb.append(jArr[i2]);
        }
        return sb.toString();
    }

    static void e() {
        try {
            File file = t;
            BufferedReader bufferedReader = new BufferedReader(new FileReader(file));
            String readLine = bufferedReader.readLine();
            bufferedReader.close();
            String[] split = readLine.trim().split(" ");
            c = Float.parseFloat(split[0]);
            d = Long.parseLong(split[1]);
            g = Long.parseLong(split[2]);
            if (split.length > 6) {
                e = Long.parseLong(split[3]);
                f = Long.parseLong(split[4]);
                h = Long.parseLong(split[5]);
                i = split[6];
            }
            if (split.length > 8) {
                o = j(split[7]);
                p = j(split[8]);
            }
            if (split.length > 10) {
                q = Integer.parseInt(split[9]);
                r = Integer.parseInt(split[10]);
            }
            a = false;
            if (g == 0) {
                g = file.lastModified();
            }
        } catch (Throwable unused) {
        }
    }

    static float f(Object obj, String str, Object... objArr) {
        try {
            return ((Number) Entry.c(obj, str, objArr)).floatValue();
        } catch (Throwable unused) {
            return -1.0f;
        }
    }

    static void g(StringBuilder sb) {
        int i2;
        long[] b2;
        try {
            l();
        } catch (Throwable unused) {
        }
        synchronized (L0.class) {
            try {
                if (a && j > 0.0f) {
                    a(false);
                }
                if (a && o != null && (b2 = b()) != null) {
                    p = b2;
                }
            } finally {
            }
        }
        synchronized (L0.class) {
            try {
                if (c >= 0.0f || d >= 0) {
                    sb.append("tripLive=");
                    sb.append(a ? 1 : 0);
                    sb.append('\n');
                    if (c >= 0.0f) {
                        sb.append("tripKm=");
                        sb.append(c);
                        sb.append('\n');
                    }
                    if (d >= 0) {
                        sb.append("tripSec=");
                        sb.append(d);
                        sb.append('\n');
                    }
                    if (e >= 0) {
                        sb.append("tripDrv=");
                        sb.append(e);
                        sb.append('\n');
                    }
                    if (f >= 0) {
                        sb.append("tripIdle=");
                        sb.append(f);
                        sb.append('\n');
                    }
                    if (i.length() > 0 && !i.equals("-")) {
                        sb.append("tripSpeedDist=");
                        sb.append(i);
                        sb.append('\n');
                    }
                    if (h > 0) {
                        sb.append("tripStart=");
                        sb.append(h);
                        sb.append('\n');
                    }
                    if (q > 0) {
                        sb.append("tripRange0=");
                        sb.append(q);
                        sb.append('\n');
                    }
                    if (r >= 0) {
                        sb.append("tripSoc0=");
                        sb.append(r);
                        sb.append('\n');
                    }
                    float f2 = k;
                    if (f2 > 0.0f && m >= f2 && l >= j) {
                        sb.append("tripUsedKwh=");
                        sb.append(m - k);
                        sb.append('\n');
                        sb.append("tripRegenKwh=");
                        sb.append(l - j);
                        sb.append('\n');
                    }
                    if (o != null && p != null) {
                        String[] strArr = {"tripMotWh", "tripGenWh", "tripClimWh", "tripLdcWh", "tripBmsWh"};
                        for (i2 = 0; i2 < 5; i2++) {
                            long[] jArr = o;
                            if (i2 >= jArr.length) {
                                break;
                            }
                            long[] jArr2 = p;
                            if (i2 >= jArr2.length) {
                                break;
                            }
                            long j2 = jArr[i2];
                            if (j2 >= 0) {
                                long j3 = jArr2[i2];
                                if (j3 >= 0) {
                                    long j4 = j3 - j2;
                                    if (j4 >= 0 && j4 < 60000) {
                                        sb.append(strArr[i2]);
                                        sb.append('=');
                                        sb.append(j4);
                                        sb.append('\n');
                                    }
                                }
                            }
                        }
                    }
                    if (g > 0) {
                        sb.append("tripEnd=");
                        sb.append(g);
                        sb.append('\n');
                    }
                }
            } finally {
            }
        }
    }

    static void h() {
        try {
            FileWriter fileWriter = new FileWriter(t);
            StringBuilder sb = new StringBuilder();
            sb.append(c);
            sb.append(" ");
            sb.append(d);
            sb.append(" ");
            sb.append(g);
            sb.append(" ");
            sb.append(e);
            sb.append(" ");
            sb.append(f);
            sb.append(" ");
            sb.append(h);
            sb.append(" ");
            sb.append(i.length() > 0 ? i : "-");
            sb.append(" ");
            sb.append(d(o));
            sb.append(" ");
            sb.append(d(p));
            sb.append(" ");
            sb.append(q);
            sb.append(" ");
            sb.append(r);
            sb.append("\n");
            fileWriter.write(sb.toString());
            fileWriter.close();
        } catch (Throwable unused) {
        }
    }

    static int i() {
        Matcher matcher;
        String[] strArr = {"com.hkmc.micom.hev", "com.hkmc.micom.bcm", "com.hkmc.micom.datc"};
        Pattern compile = Pattern.compile("mDisplaySoc\\D{0,6}?(\\d+)");
        int i2 = 0;
        while (true) {
            int i3 = -1;
            if (i2 >= 3) {
                return -1;
            }
            String str = strArr[i2];
            File file = new File("/data/system/casper-ev-open-trip-dump.txt");
            try {
                IBinder iBinder = (IBinder) Entry.w(str);
                if (iBinder != null) {
                    FileOutputStream fileOutputStream = new FileOutputStream(file);
                    iBinder.dump(fileOutputStream.getFD(), new String[0]);
                    fileOutputStream.close();
                    BufferedReader bufferedReader = new BufferedReader(new FileReader(file));
                    try {
                        String readLine;
                        while ((readLine = bufferedReader.readLine()) != null) {
                            matcher = compile.matcher(readLine);
                            if (matcher.find()) {
                                int parseInt = Integer.parseInt(matcher.group(1));
                                if (parseInt >= 0 && parseInt <= 200) {
                                    i3 = parseInt;
                                }
                                file.delete();
                                return i3;
                            }
                        }
                    } finally {
                        bufferedReader.close();
                    }
                }
            } catch (Throwable unused) {
            }
            file.delete();
            i2++;
        }
    }

    static long[] j(String str) {
        try {
            String[] split = str.split(",");
            if (split.length != 4 && split.length != 5) {
                return null;
            }
            long[] jArr = new long[5];
            jArr[4] = -1;
            for (int i2 = 0; i2 < split.length; i2++) {
                jArr[i2] = Long.parseLong(split[i2]);
            }
            return jArr;
        } catch (Throwable unused) {
            return null;
        }
    }

    static void k() {
        if (s) {
            return;
        }
        s = true;
        e();
        Thread thread = new Thread(new K0(), "evl-trip");
        thread.setDaemon(true);
        thread.start();
    }

    static synchronized void l() throws Exception {
        synchronized (L0.class) {
            try {
                Object w = Entry.w("tm_hscan_service");
                if (w == null) {
                    return;
                }
                int f2 = (int) f(w, "getEvRdy", new Object[0]);
                float f3 = f(w, "getOdometer", (byte) 0);
                float f4 = f(w, "getStartOdometer", (byte) 0);
                if (f2 == 1) {
                    if (!a) {
                        a = true;
                        g = 0L;
                        c = -1.0f;
                        d = -1L;
                        e = -1L;
                        f = -1L;
                        i = "";
                        h = System.currentTimeMillis();
                        m = -1.0f;
                        l = -1.0f;
                        k = -1.0f;
                        j = -1.0f;
                        n = true;
                        p = null;
                        o = null;
                        r = -1;
                        q = -1;
                    }
                    if (n && a(true)) {
                        n = false;
                    }
                    long[] b2 = b();
                    if (b2 != null) {
                        if (o == null) {
                            o = b2;
                        }
                        p = b2;
                    }
                    if (q < 0) {
                        float f5 = f(w, "ableDriveDistance", (byte) 0);
                        if (f5 > 0.0f && f5 < 2000.0f) {
                            q = Math.round(f5);
                        }
                    }
                    if (r < 0) {
                        r = i();
                    }
                    if (f4 > 0.0f) {
                        b = f4;
                    }
                    if (f3 > 0.0f) {
                        float f6 = b;
                        if (f6 > 0.0f && f3 >= f6 && f3 - f6 < 2000.0f) {
                            c = f3 - f6;
                        }
                    }
                    long f7 = (long) f(w, "getEngineRunningTime", new Object[0]);
                    if (f7 >= 0 && f7 < 86400) {
                        d = f7;
                    }
                    long f8 = (long) f(w, "getCarInfoEnginDriveTime", new Object[0]);
                    long f9 = (long) f(w, "getCarInfoEnginIdleTime", new Object[0]);
                    if (f8 >= 0 && f8 < 86400) {
                        e = f8;
                    }
                    if (f9 >= 0 && f9 < 86400) {
                        f = f9;
                    }
                    String c2 = c(w, "getSpeedDistKM");
                    if (c2.length() > 0) {
                        i = c2;
                    }
                    h();
                } else if (f2 == 0 && a) {
                    a = false;
                    g = System.currentTimeMillis();
                    if (f3 > 0.0f) {
                        float f10 = b;
                        if (f10 > 0.0f && f3 >= f10 && f3 - f10 < 2000.0f) {
                            c = f3 - f10;
                        }
                    }
                    a(false);
                    long[] b3 = b();
                    if (b3 != null && o != null) {
                        p = b3;
                    }
                    h();
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    static long m(byte[] bArr, int i2) {
        return (bArr[i2 + 3] & 255) | ((bArr[i2] & 255) << 24) | ((bArr[i2 + 1] & 255) << 16) | ((bArr[i2 + 2] & 255) << 8);
    }
}
