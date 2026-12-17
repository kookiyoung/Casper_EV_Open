package casper.ev.open.vehicle;

import android.content.ContentResolver;
import android.content.Context;
import android.provider.Settings;
import hmgapi.hook.MethodHook;
import hmgapi.hook.ModContext;
import java.lang.reflect.Member;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

/* renamed from: casper.ev.open.vehicle.o, reason: case insensitive filesystem */
/* loaded from: classes.dex */
final class C0028o {
    static final String a = "com.android.btsettings";
    static final String c = "evl_proj_phones";
    static boolean d = false;
    static final long f = 240000;
    static final long g = 45000;
    static volatile long h;
    static volatile boolean i;
    static final Set<String> b = new HashSet(Arrays.asList("bt_device_connected", "bt_device_connected_new", "hf_connection_status", "audio_connection_status", "hf_audio_connection_status", "bt_device_a2dp_connected"));
    static final Pattern e = Pattern.compile("bt_(connection_(error|failed)|auto_?connect).*|.*connect(ion)?_fail.*");

    private C0028o() {
    }

    static void a(ClassLoader classLoader) throws Exception {
        if (d) {
            return;
        }
        d = true;
        Class.forName("hmgapi.hook.Bridge", false, C0028o.class.getClassLoader()).getMethod("hookMethod", Member.class, MethodHook.class).invoke(null, Class.forName("com.android.settings2.bluetooth.iO", false, classLoader).getDeclaredMethod("a", String.class, Context.class, Integer.TYPE), new C0026n());
    }

    static boolean b(Context context, String str) {
        if (str != null && str.length() != 0) {
            try {
                String string = Settings.System.getString(context.getContentResolver(), c);
                if (string == null) {
                    return false;
                }
                for (String str2 : string.split("\n")) {
                    if (str2.equals(str)) {
                        return true;
                    }
                }
            } catch (Throwable unused) {
            }
        }
        return false;
    }

    static void c(Context context, String str) {
        if (context == null || str == null || str.length() == 0 || str.indexOf(10) >= 0) {
            return;
        }
        try {
            ContentResolver contentResolver = context.getContentResolver();
            String string = Settings.System.getString(contentResolver, c);
            StringBuilder sb = new StringBuilder(str);
            if (string != null) {
                int i2 = 1;
                for (String str2 : string.split("\n")) {
                    if (str2.length() != 0 && !str2.equals(str) && i2 < 4) {
                        sb.append('\n');
                        sb.append(str2);
                        i2++;
                    }
                }
            }
            if (sb.toString().equals(string)) {
                return;
            }
            Settings.System.putString(contentResolver, c, sb.toString());
        } catch (Throwable th) {
            ModContext modContext = Entry.t;
            if (modContext != null) {
                modContext.error("vehicle: remember projection phone", th);
            }
        }
    }

    static boolean d() {
        return "t".equals(C0022l.b("persist.sys.iap2.wifi"));
    }
}
