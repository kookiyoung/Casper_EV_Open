package casper.ev.open.app;

import android.os.IBinder;
import android.os.Parcel;
import android.os.SystemClock;
import dalvik.system.PathClassLoader;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.ConcurrentHashMap;

/* renamed from: casper.ev.open.app.g, reason: case insensitive filesystem */
/* loaded from: classes.dex */
abstract class AbstractC0024g {

    static int f120a = -2;

    /**
     * Exact 64-color Gen5W factory custom ambient wheel palette (verified in HMG-API Commands.PALETTE
     * and nmz787/gen5w-ambient-sound). Always sent as {0, R}, {0, G}, {0, B} to setSMLRGB.
     */
    static final int[] b = {
        0x1043f4, 0x102ef2, 0x1020ef, 0x211cef, 0x2f1cef, 0x401cef, 0x521cef, 0x641cef,
        0x781cef, 0x881def, 0x9b21ef, 0xa923ef, 0xb723ea, 0xc121e0, 0xcc1fd2, 0xd51bc0,
        0xdd17ae, 0xe41399, 0xeb0e99, 0xef0a74, 0xf60660, 0xfa0451, 0xfe0145, 0xff321d,
        0xff4423, 0xff5027, 0xff6930, 0xff7835, 0xff8f3e, 0xffa646, 0xffc04f, 0xffd356,
        0xffe55c, 0xfff362, 0xfefd66, 0xffffff, 0xf4fd66, 0xe8fd66, 0xd9fd66, 0xcbfd63,
        0xb7f962, 0xa8f362, 0x95eb62, 0x84e562, 0x75df62, 0x68dd62, 0x5dde69, 0x51e176,
        0x47e785, 0x3eee98, 0x35f5a9, 0x2cfabd, 0x25facf, 0x1efae1, 0x19faed, 0x14faf9,
        0x10f4fc, 0x10e6fc, 0x10d2fc, 0x10bbfc, 0x10a3fc, 0x108afc, 0x106ffc, 0x1059f8
    };

    static final ConcurrentHashMap<String, IBinder> BINDER_CACHE = new ConcurrentHashMap<>();
    static final ConcurrentHashMap<String, String> DESCRIPTOR_CACHE = new ConcurrentHashMap<>();
    static final ConcurrentHashMap<String, Long> MISS_TIME_CACHE = new ConcurrentHashMap<>();
    private static final long MISS_COOLDOWN_MS = 2500L;
    static volatile Method GET_SERVICE_METHOD = null;

    static String getCachedDescriptor(String svcName, IBinder binder) {
        if (binder == null) return null;
        String cached = DESCRIPTOR_CACHE.get(svcName);
        if (cached != null) {
            return cached.length() > 0 ? cached : null;
        }
        try {
            String desc = binder.getInterfaceDescriptor();
            DESCRIPTOR_CACHE.put(svcName, desc != null ? desc : "");
            return (desc != null && desc.length() > 0) ? desc : null;
        } catch (Throwable unused) {
            return null;
        }
    }

    static boolean a() {
        return n("com.hkmc.micom.power") != null;
    }

    static int b() {
        return c("com.hkmc.micom.videosetup", "com.hkmc.setup.IVideoSetupService", 5, null, true, -1);
    }

    static int c(String str, String str2, int i, Integer num, boolean z, int i2) {
        IBinder n = n(str);
        if (n == null) {
            return i2;
        }
        Parcel obtain = Parcel.obtain();
        Parcel obtain2 = Parcel.obtain();
        try {
            obtain.writeInterfaceToken(str2);
            if (num != null) {
                obtain.writeInt(num.intValue());
            }
            if (n.transact(i, obtain, obtain2, 0)) {
                obtain2.readException();
                return z ? obtain2.readInt() : 0;
            }
        } catch (Exception unused) {
        } finally {
            obtain.recycle();
            obtain2.recycle();
        }
        return i2;
    }

    static int[] d(String str, String str2, int i) {
        IBinder n = n(str);
        if (n == null) {
            return null;
        }
        Parcel obtain = Parcel.obtain();
        Parcel obtain2 = Parcel.obtain();
        try {
            obtain.writeInterfaceToken(str2);
            if (n.transact(i, obtain, obtain2, 0)) {
                obtain2.readException();
                return obtain2.createIntArray();
            }
        } catch (Exception unused) {
        } finally {
            obtain.recycle();
            obtain2.recycle();
        }
        return null;
    }

    static int e(String str, String str2, int i, int... iArr) {
        IBinder n = n(str);
        if (n == null) {
            return -1;
        }
        Parcel obtain = Parcel.obtain();
        Parcel obtain2 = Parcel.obtain();
        try {
            obtain.writeInterfaceToken(str2);
            for (int i2 : iArr) {
                obtain.writeInt(i2);
            }
            if (n.transact(i, obtain, obtain2, 0)) {
                obtain2.readException();
                return 0;
            }
        } catch (Exception unused) {
        } finally {
            obtain.recycle();
            obtain2.recycle();
        }
        return -1;
    }

    static boolean f() {
        return c("com.hkmc.micom.videosetup", "com.hkmc.setup.IVideoSetupService", 7, 10, false, -1) == 0;
    }

    static boolean g() {
        return n("casper.ev.open.vehicle") != null || s() > 0;
    }

    static int h() {
        return c("com.hkmc.micom.power", "com.hkmc.power.IMicomPowerService", 11, null, true, -1);
    }

    static boolean i() {
        return c("com.hkmc.micom.system", "com.hkmc.micom.ISystemService", 36, null, true, -1) == 1
            && c("com.hkmc.micom.system", "com.hkmc.micom.ISystemService", 33, null, true, -1) == 0;
    }

    /** Ultra-fast (<0.5ms) UID-1000 SML command via casper.ev.open.vehicle transact(10). */
    private static boolean vehicleAmbient(int op, int val) {
        IBinder v = n("casper.ev.open.vehicle");
        if (v == null) {
            return false;
        }
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInt(op);
            data.writeInt(val);
            if (v.transact(10, data, reply, 0)) {
                String res = reply.readString();
                return "ok".equals(res);
            }
        } catch (Throwable unused) {
        } finally {
            data.recycle();
            reply.recycle();
        }
        return false;
    }

    /** Ultra-fast (<1.5ms) reverse gear / rear-camera detection matching VehicleActivity.v2(9). */
    static boolean isReverseActive() {
        IBinder v = n("casper.ev.open.vehicle");
        if (v != null) {
            Parcel data = Parcel.obtain();
            Parcel reply = Parcel.obtain();
            try {
                if (v.transact(9, data, reply, 0)) {
                    String s = reply.readString();
                    if (s != null) {
                        if (hasKeyVal(s, "gear=", "7")) {
                            return true;
                        }
                        if (s.indexOf("gear=") >= 0) {
                            return false;
                        }
                        if (hasKeyVal(s, "rearCam=", "1")) {
                            return true;
                        }
                    }
                }
            } catch (Throwable unused) {
            } finally {
                data.recycle();
                reply.recycle();
            }
        }
        // Fallback: direct com.hkmc.micom.mode rear camera query (transact 29)
        IBinder modeSvc = n("com.hkmc.micom.mode");
        if (modeSvc != null) {
            Parcel d2 = Parcel.obtain();
            Parcel r2 = Parcel.obtain();
            try {
                String desc = getCachedDescriptor("com.hkmc.micom.mode", modeSvc);
                if (desc != null) {
                    d2.writeInterfaceToken(desc);
                }
                if (modeSvc.transact(29, d2, r2, 0)) {
                    r2.readException();
                    return r2.readInt() == 1;
                }
            } catch (Throwable unused) {
            } finally {
                d2.recycle();
                r2.recycle();
            }
        }
        return false;
    }

    private static boolean hasKeyVal(String dump, String prefix, String want) {
        int idx = dump.indexOf(prefix);
        if (idx < 0) {
            return false;
        }
        int start = idx + prefix.length();
        int len = dump.length();
        int end = dump.indexOf('\n', start);
        if (end < 0) end = len;
        while (start < end && dump.charAt(start) <= ' ') start++;
        while (end > start && dump.charAt(end - 1) <= ' ') end--;
        return (end - start) == want.length() && dump.regionMatches(start, want, 0, want.length());
    }

    static void j() {
        if (vehicleAmbient(4, 0)) {
            return;
        }
        c("com.hkmc.micom.system", "com.hkmc.micom.ISystemService", 76, null, false, -1);
    }

    static void k(int i) {
        if (i != 1 && i != 2) {
            i = 1;
        }
        q(i != 1 ? 1 : 2);
        q(i);
    }

    static boolean l() {
        return c("com.hkmc.micom.power", "com.hkmc.power.IMicomPowerService", 9, 0, false, -1) == 0;
    }

    static boolean m() {
        boolean z = c("com.hkmc.micom.power", "com.hkmc.power.IMicomPowerService", 9, 1, false, -1) == 0;
        try {
            Thread.sleep(700L);
        } catch (InterruptedException unused) {
        }
        if (h() == 1) {
            return e("com.hkmc.micom.power", "com.hkmc.power.IMicomPowerService", 10, 1, 0, 1, 1) == 0;
        }
        return z;
    }

    static IBinder n(String str) {
        IBinder cached = BINDER_CACHE.get(str);
        if (cached != null) {
            if (cached.isBinderAlive()) {
                return cached;
            }
            BINDER_CACHE.remove(str);
            DESCRIPTOR_CACHE.remove(str);
        }
        long now = SystemClock.elapsedRealtime();
        Long lastMiss = MISS_TIME_CACHE.get(str);
        if (lastMiss != null && (now - lastMiss.longValue()) < MISS_COOLDOWN_MS) {
            return null;
        }
        try {
            Method m = GET_SERVICE_METHOD;
            if (m == null) {
                m = Class.forName("android.os.ServiceManager").getMethod("getService", String.class);
                GET_SERVICE_METHOD = m;
            }
            IBinder b2 = (IBinder) m.invoke(null, str);
            if (b2 != null) {
                BINDER_CACHE.put(str, b2);
                MISS_TIME_CACHE.remove(str);
            } else {
                BINDER_CACHE.remove(str);
                MISS_TIME_CACHE.put(str, Long.valueOf(now));
            }
            return b2;
        } catch (Exception unused) {
            MISS_TIME_CACHE.put(str, Long.valueOf(now));
            return null;
        }
    }

    /** Set SML ambient brightness: 1 = OFF, 2..11 = levels 1..10. */
    static boolean o(int i) {
        int clamped = Math.max(1, Math.min(11, i));
        if (vehicleAmbient(1, clamped)) {
            return true;
        }
        IBinder n = n("com.hkmc.micom.system");
        if (n == null) {
            return false;
        }
        Parcel obtain = Parcel.obtain();
        Parcel obtain2 = Parcel.obtain();
        try {
            obtain.writeInterfaceToken("com.hkmc.micom.ISystemService");
            obtain.writeInt(5);
            obtain.writeInt(clamped);
            if (n.transact(77, obtain, obtain2, 0)) {
                obtain2.readException();
                return true;
            }
        } catch (Exception unused) {
        } finally {
            obtain.recycle();
            obtain2.recycle();
        }
        return false;
    }

    private static final int[][] CASPER_9BIT_PALETTE = {
        {255, 255, 255, 485, 498, 506}, // White
        {255,   0,   0, 255,   3,  10}, // Red (CUSTOM45)
        {  0, 128, 255, 280, 398, 509}, // Blue
        {255, 200,   0, 510, 424, 273}, // Yellow
        {  0, 255, 100, 259, 455, 448}, // Green
    };

    /** Set SML ambient RGB color mapped to verified 9-bit Casper palette. */
    static int p(int i) {
        int t = t(i) & 0xFFFFFF;
        int r8 = (t >> 16) & 0xFF;
        int g8 = (t >> 8) & 0xFF;
        int b8 = t & 0xFF;
        int bestIdx = 0;
        int bestDist = Integer.MAX_VALUE;
        for (int idx = 0; idx < CASPER_9BIT_PALETTE.length; idx++) {
            int dr = r8 - CASPER_9BIT_PALETTE[idx][0];
            int dg = g8 - CASPER_9BIT_PALETTE[idx][1];
            int db = b8 - CASPER_9BIT_PALETTE[idx][2];
            int d = dr * dr + dg * dg + db * db;
            if (d < bestDist) {
                bestDist = d;
                bestIdx = idx;
            }
        }
        int r9 = CASPER_9BIT_PALETTE[bestIdx][3];
        int g9 = CASPER_9BIT_PALETTE[bestIdx][4];
        int b9 = CASPER_9BIT_PALETTE[bestIdx][5];
        int packed = ((r9 & 0x100) << 16) | ((g9 & 0x100) << 17) | ((b9 & 0x100) << 18)
                   | ((r9 & 0xFF) << 16) | ((g9 & 0xFF) << 8) | (b9 & 0xFF);
        if (vehicleAmbient(2, packed)) {
            return t;
        }
        int s = s();
        IBinder n = n("com.hkmc.micom.system");
        if (s <= 0 || n == null) {
            return -1;
        }
        Parcel obtain = Parcel.obtain();
        Parcel obtain2 = Parcel.obtain();
        try {
            obtain.writeInterfaceToken("com.hkmc.micom.ISystemService");
            obtain.writeByteArray(new byte[]{(byte) ((r9 >> 8) & 1), (byte) r9});
            obtain.writeByteArray(new byte[]{(byte) ((g9 >> 8) & 1), (byte) g9});
            obtain.writeByteArray(new byte[]{(byte) ((b9 >> 8) & 1), (byte) b9});
            if (n.transact(s, obtain, obtain2, 0)) {
                obtain2.readException();
                return t;
            }
        } catch (Exception unused) {
        } finally {
            obtain.recycle();
            obtain2.recycle();
        }
        return -1;
    }

    static boolean q(int i) {
        return c("com.hkmc.micom.videosetup", "com.hkmc.setup.IVideoSetupService", 4, Integer.valueOf(i), false, -1) == 0;
    }

    /** Set SML drive-mode link: z=false -> 1 (unlink so custom RGB works), z=true -> 2 (link to drive mode). */
    static boolean r(boolean z) {
        int val = z ? 2 : 1;
        if (vehicleAmbient(3, val)) {
            return true;
        }
        IBinder n = n("com.hkmc.micom.system");
        if (n == null) {
            return false;
        }
        Parcel obtain = Parcel.obtain();
        Parcel obtain2 = Parcel.obtain();
        try {
            obtain.writeInterfaceToken("com.hkmc.micom.ISystemService");
            obtain.writeInt(9);
            obtain.writeInt(val);
            if (n.transact(77, obtain, obtain2, 0)) {
                obtain2.readException();
                return true;
            }
        } catch (Exception unused) {
        } finally {
            obtain.recycle();
            obtain2.recycle();
        }
        return false;
    }

    static int s() {
        int cached = f120a;
        if (cached != -2) {
            return cached;
        }
        int code = -1;
        for (String jarPath : new String[]{"/system/framework/automotive.jar", "/system/framework/com.hkmc.ext.hcan.jar"}) {
            try {
                PathClassLoader hcan = new PathClassLoader(jarPath, AbstractC0024g.class.getClassLoader());
                Field f2 = Class.forName("com.hkmc.micom.ISystemService$Stub", false, hcan).getDeclaredField("TRANSACTION_setSMLRGB");
                f2.setAccessible(true);
                code = f2.getInt(null);
                break;
            } catch (Throwable unused2) {
            }
        }
        if (code == -1 && n("com.hkmc.micom.system") != null) {
            code = 78;
        }
        f120a = code;
        return code;
    }

    static int t(int i) {
        int r = (i >> 16) & 255;
        int g = (i >> 8) & 255;
        int bl = i & 255;
        int best = b[0];
        long bestDist = Long.MAX_VALUE;
        for (int cand : b) {
            long dr = ((cand >> 16) & 255) - r;
            long dg = ((cand >> 8) & 255) - g;
            long db = (cand & 255) - bl;
            long dist = (3L * dr * dr) + (4L * dg * dg) + (2L * db * db);
            if (dist < bestDist) {
                bestDist = dist;
                best = cand;
            }
        }
        return best;
    }

    static int u() {
        return c("com.hkmc.micom.system", "com.hkmc.micom.ISystemService", 33, null, true, -1);
    }
}
