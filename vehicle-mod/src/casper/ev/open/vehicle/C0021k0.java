package casper.ev.open.vehicle;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Parcel;
import hmgapi.hook.MethodHook;
import hmgapi.hook.ModContext;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileReader;
import java.lang.reflect.Field;
import java.lang.reflect.Member;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Locale;

/* renamed from: casper.ev.open.vehicle.k0, reason: case insensitive filesystem */
/* loaded from: classes.dex */
final class C0021k0 {
    static final String a = "com.mobis.splitscreen.right";
    static final String b = "casper.ev.open.app.NOW_PLAYING";
    static Context c = null;
    static String d = "";
    static long e = 0;
    static long f = 0;
    static String g = "";
    static byte[] h = null;
    static boolean i = false;
    static String j = "";
    static final String l = "/data/data/casper.ev.open.app/files/osdpopup.conf";
    static long m;
    static long p;
    static boolean q;
    static final String[][] k = {new String[]{"com.mobis.splitscreen.right.connectivity.n", "cr", "int"}, new String[]{"com.mobis.splitscreen.right.v.a", "eR", ""}, new String[]{"com.mobis.splitscreen.right.media.a", "w", ""}, new String[]{"com.mobis.splitscreen.right.p.j", "w", ""}, new String[]{"com.mobis.splitscreen.right.d.a", "w", ""}};
    static boolean n = false;
    static final File o = new File("/data/data/casper.ev.open.app/files/dash.on");

    private C0021k0() {
    }

    static boolean a() {
        return true;
    }

    static void b(String str, String str2, byte[] bArr, Long l2, Long l3, Integer num, Integer num2, Integer num3, Integer num4) {
        StringBuilder sb = new StringBuilder();
        sb.append(num3);
        sb.append("|");
        sb.append(str);
        sb.append("|");
        sb.append(str2);
        sb.append("|");
        sb.append(bArr == null ? 0 : bArr.length);
        String sb2 = sb.toString();
        long currentTimeMillis = System.currentTimeMillis();
        boolean equals = sb2.equals(d);
        if (!equals || currentTimeMillis - e >= 300) {
            Intent className = new Intent(b).setClassName("casper.ev.open.app", "casper.ev.open.app.NowPlayingReceiver");
            className.putExtra("title", str);
            className.putExtra("artist", str2);
            if (l2 != null) {
                className.putExtra("current", l2.longValue());
            }
            if (l3 != null) {
                className.putExtra("total", l3.longValue());
            }
            if (num != null) {
                className.putExtra("playState", num.intValue());
            }
            if (num2 != null) {
                className.putExtra("playPause", num2.intValue());
            }
            if (num3 != null) {
                className.putExtra("app", num3.intValue());
            }
            if (num4 != null) {
                className.putExtra("avOn", num4.intValue());
            }
            String str3 = str + "|" + str2;
            if (!equals && bArr != null && bArr.length > 0) {
                h = j(bArr);
                g = str3;
            }
            if (!equals && ((bArr == null || bArr.length == 0) && !str3.equals(g))) {
                h = null;
            }
            if (h != null && str3.equals(g) && (!equals || currentTimeMillis - f > 2000)) {
                className.putExtra("art", h);
                className.putExtra("artKey", g);
                f = currentTimeMillis;
            }
            className.addFlags(32);
            d = sb2;
            e = currentTimeMillis;
            c.sendBroadcast(className);
        }
    }

    static Object c(Object obj, String str) {
        try {
            return obj.getClass().getMethod(str, null).invoke(obj, null);
        } catch (Throwable unused) {
            return null;
        }
    }

    static void d(Method method, ClassLoader classLoader) throws Exception {
        method.invoke(null, Class.forName("com.mobis.splitscreen.right.a.c", false, classLoader).getDeclaredMethod("a", Class.forName("com.hkmc.splitaidl.DriveModeSplitStatus", false, classLoader)), new C0017i0());
        ModContext modContext = Entry.t;
        if (modContext != null) {
            modContext.log("vehicle: drive mode from the split-screen panel");
        }
    }

    static void e(Object obj, Method method, ClassLoader classLoader) {
        C0019j0 c0019j0 = new C0019j0();
        for (String[] strArr : k) {
            try {
                Class<?> cls = Class.forName(strArr[0], false, classLoader);
                method.invoke(null, strArr[2].equals("int") ? cls.getDeclaredMethod(strArr[1], Integer.TYPE) : cls.getDeclaredMethod(strArr[1], null), c0019j0);
                ModContext modContext = Entry.t;
                if (modContext != null) {
                    modContext.log("vehicle: music popup hook " + strArr[0] + "." + strArr[1]);
                }
            } catch (Throwable unused) {
                ModContext modContext2 = Entry.t;
                if (modContext2 != null) {
                    modContext2.log("vehicle: music popup hook missing " + strArr[0] + "." + strArr[1]);
                }
            }
        }
    }

    static void f(Context context, ClassLoader classLoader) throws Exception {
        if (i) {
            return;
        }
        i = true;
        c = context;
        Class<?> cls = Class.forName("hmgapi.hook.Bridge", false, C0021k0.class.getClassLoader());
        String[] strArr = {"ConnectivitySplitStatus", "BtAudioSplitStatus", "MediaSplitStatus", "MusicStreamingSplitStatus"};
        for (int i2 = 0; i2 < 4; i2++) {
            try {
                cls.getMethod("hookMethod", Member.class, MethodHook.class).invoke(null, Class.forName("com.hkmc.splitaidl." + strArr[i2], false, classLoader).getField("CREATOR").get(null).getClass().getMethod("createFromParcel", Parcel.class), new C0015h0(i2));
            } catch (Throwable unused) {
            }
        }
        try {
            e(null, cls.getMethod("hookMethod", Member.class, MethodHook.class), classLoader);
        } catch (Throwable unused2) {
        }
        try {
            d(cls.getMethod("hookMethod", Member.class, MethodHook.class), classLoader);
        } catch (Throwable unused3) {
        }
    }

    static boolean g() {
        long currentTimeMillis = System.currentTimeMillis();
        if (currentTimeMillis - m < 3000) {
            return n;
        }
        m = currentTimeMillis;
        boolean z2 = false;
        BufferedReader bufferedReader = null;
        try {
            bufferedReader = new BufferedReader(new FileReader(l));
            while (true) {
                String readLine = bufferedReader.readLine();
                if (readLine == null) {
                    break;
                }
                String trim = readLine.trim();
                if (trim.equals("popup=0")) {
                    z2 = false;
                } else if (trim.equals("popup=1")) {
                    z2 = true;
                }
            }
        } catch (Throwable unused) {
        } finally {
            if (bufferedReader != null) {
                try {
                    bufferedReader.close();
                } catch (Throwable unused2) {
                }
            }
        }
        n = z2;
        return z2;
    }

    static void h(Object obj) {
        if (obj == null || c == null || !a()) {
            return;
        }
        b((String) c(obj, "getSongTitle"), (String) c(obj, "getArtistName"), (byte[]) c(obj, "getAlbumArt"), (Long) c(obj, "getCurrentTime"), (Long) c(obj, "getTotalTime"), (Integer) c(obj, "getPlayState"), (Integer) c(obj, "getPlayPauseState"), (Integer) c(obj, "getConnectivityApp"), (Integer) c(obj, "getAvOnState"));
    }

    static void i(int i2, Object obj) {
        Field[] fieldArr;
        if (obj == null || c == null || !a()) {
            return;
        }
        String str = null;
        String str2 = null;
        Long l2 = null;
        Long l3 = null;
        byte[] bArr = null;
        for (Method method : obj.getClass().getMethods()) {
            if (method.getParameterTypes().length == 0 && method.getDeclaringClass() != Object.class) {
                String lowerCase = method.getName().toLowerCase(Locale.US);
                if (lowerCase.startsWith("get") || lowerCase.startsWith("is")) {
                    try {
                        Object invoke = method.invoke(obj, null);
                        if (invoke instanceof String) {
                            if (str == null && (lowerCase.contains("title") || lowerCase.contains("song"))) {
                                str = (String) invoke;
                            } else if (str2 == null && lowerCase.contains("artist")) {
                                str2 = (String) invoke;
                            }
                        } else if ((invoke instanceof byte[]) && (lowerCase.contains("art") || lowerCase.contains("album") || lowerCase.contains("image"))) {
                            byte[] bArr2 = (byte[]) invoke;
                            if (bArr2.length > 0) {
                                bArr = bArr2;
                            }
                        } else if ((invoke instanceof Bitmap) && bArr == null && (lowerCase.contains("art") || lowerCase.contains("album"))) {
                            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                            ((Bitmap) invoke).compress(Bitmap.CompressFormat.JPEG, 90, byteArrayOutputStream);
                            bArr = byteArrayOutputStream.toByteArray();
                        } else if ((invoke instanceof Number) && !(invoke instanceof Float) && !(invoke instanceof Double)) {
                            long longValue = ((Number) invoke).longValue();
                            if (l2 == null && (lowerCase.contains("current") || lowerCase.contains("elapsed") || lowerCase.contains("position") || lowerCase.contains("playtime"))) {
                                l2 = Long.valueOf(longValue);
                            } else if (l3 == null && (lowerCase.contains("total") || lowerCase.contains("duration"))) {
                                l3 = Long.valueOf(longValue);
                            }
                        }
                    } catch (Throwable unused) {
                    }
                }
            }
        }
        Field[] fields = obj.getClass().getFields();
        int length = fields.length;
        Long l4 = l2;
        int i3 = 0;
        Integer num = null;
        String str3 = str;
        Long l5 = l3;
        String str4 = str2;
        while (i3 < length) {
            Field field = fields[i3];
            if (Modifier.isStatic(field.getModifiers())) {
                fieldArr = fields;
            } else {
                fieldArr = fields;
                String lowerCase2 = field.getName().toLowerCase(Locale.US);
                try {
                    Object obj2 = field.get(obj);
                    if (obj2 instanceof String) {
                        if (str3 == null && (lowerCase2.contains("title") || lowerCase2.contains("song"))) {
                            str3 = (String) obj2;
                        } else if (str4 == null && lowerCase2.contains("artist")) {
                            str4 = (String) obj2;
                        }
                    } else if (obj2 instanceof Long) {
                        if (l4 == null && lowerCase2.contains("position")) {
                            l4 = Long.valueOf(((Long) obj2).longValue() / 1000);
                        } else if (l5 == null && lowerCase2.contains("length")) {
                            l5 = Long.valueOf(((Long) obj2).longValue() / 1000);
                        }
                    } else if ((obj2 instanceof Integer) && lowerCase2.contains("playpause")) {
                        num = (Integer) obj2;
                    }
                } catch (Throwable unused2) {
                }
            }
            i3++;
            fields = fieldArr;
        }
        b(str3, str4, bArr, l4, l5, null, num, Integer.valueOf(i2 + 9), null);
    }

    static byte[] j(byte[] bArr) {
        try {
            Bitmap decodeByteArray = BitmapFactory.decodeByteArray(bArr, 0, bArr.length);
            if (decodeByteArray == null) {
                if (bArr.length < 300000) {
                    return bArr;
                }
                return null;
            }
            int width = decodeByteArray.getWidth();
            int height = decodeByteArray.getHeight();
            int max = Math.max(width, height);
            if (max > 300) {
                Bitmap createScaledBitmap = Bitmap.createScaledBitmap(decodeByteArray, Math.max(1, (width * 300) / max), Math.max(1, (height * 300) / max), true);
                if (createScaledBitmap != decodeByteArray) {
                    decodeByteArray.recycle();
                }
                decodeByteArray = createScaledBitmap;
            }
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            decodeByteArray.compress(Bitmap.CompressFormat.JPEG, 85, byteArrayOutputStream);
            decodeByteArray.recycle();
            return byteArrayOutputStream.toByteArray();
        } catch (Throwable unused) {
            if (bArr.length < 300000) {
                return bArr;
            }
            return null;
        }
    }
}
