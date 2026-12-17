package casper.ev.open.vehicle;

import android.content.Context;
import hmgapi.hook.MethodHook;
import hmgapi.hook.ModContext;
import java.lang.reflect.Member;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/* loaded from: classes.dex */
final class R0 {
    static final String a = "com.mobis.voicehandler";
    static final int b = 221000;
    static boolean c;
    static long f;
    static final Set<String> d = new HashSet(Arrays.asList("씨에스", "시에스", "씨에쓰", "시에쓰", "씨애스", "씨이에스", "cs", "c.s", "씨s", "c에스"));
    static final Set<String> e = new HashSet(Arrays.asList("씨비에스", "지비에스", "씨비", "씨에스", "시에스", "씨비애스"));
    static final Pattern g = Pattern.compile("(\"text\"\\s*:\\s*\")(?:씨|씨에|씨에스|씨비|씨비에스|cs|CS|c s|C S|씨s|CBS)(\")");

    private R0() {
    }

    /* JADX WARN: Removed duplicated region for block: B:36:0x00d7  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    static void a(Context context, ClassLoader classLoader) throws Exception {
        char c2;
        char c3;
        ModContext modContext;
        ModContext modContext2;
        if (c) {
            return;
        }
        c = true;
        Class<?> cls = Class.forName("com.mobis.voicehandler.manager.ar", false, classLoader);
        Class<?> cls2 = Class.forName("com.mediazen.vrmservice.jni.IVrmVuiCall$VrmResultParam", false, classLoader);
        Method method = cls2.getMethod("getNCommandID", null);
        Method method2 = cls2.getMethod("getStrDisplay", null);
        Method method3 = cls2.getMethod("getStrRecognition", null);
        Method method4 = Class.forName("hmgapi.hook.Bridge", false, R0.class.getClassLoader()).getMethod("hookMethod", Member.class, MethodHook.class);
        try {
            method4.invoke(null, Class.forName("com.mobis.voicehandler.manager.am", false, classLoader).getDeclaredMethod("DictationResultNoti", String.class), new O0());
        } catch (Throwable th) {
            ModContext modContext3 = Entry.t;
            if (modContext3 != null) {
                modContext3.error("vehicle: voice CS live text", th);
            }
        }
        try {
            int i = 0;
            for (Method method5 : Class.forName("com.mobis.voicehandler.manager.l", false, classLoader).getDeclaredMethods()) {
                if (method5.getName().equals("OnVrmStatusChanged")) {
                    Class<?>[] parameterTypes = method5.getParameterTypes();
                    if (parameterTypes.length == 3 && parameterTypes[2] == String.class) {
                        method4.invoke(null, method5, new P0());
                        i++;
                    }
                }
            }
            if (i == 0 && (modContext2 = Entry.t) != null) {
                modContext2.log("vehicle: voice CS live text: status listener not found");
            }
        } catch (Throwable th4) {
            modContext = Entry.t;
            if (modContext != null) {
                modContext.error("vehicle: voice CS live text (status)", th4);
            }
        }
        c2 = 0;
        c3 = 1;
        Class<?>[] clsArr22 = new Class[2];
        clsArr22[c2] = cls2;
        clsArr22[c3] = Integer.TYPE;
        Method declaredMethod22 = cls.getDeclaredMethod("VUI_RecognizeResult_Noti", clsArr22);
        Q0 q022 = new Q0(method, method2, method3, context);
        Object[] objArr22 = new Object[2];
        objArr22[c2] = declaredMethod22;
        objArr22[c3] = q022;
        method4.invoke(null, objArr22);
    }

    static String b(String str) {
        return str == null ? "" : str.replace(" ", "").replace(" ", "").trim().toLowerCase(Locale.ROOT);
    }
}
