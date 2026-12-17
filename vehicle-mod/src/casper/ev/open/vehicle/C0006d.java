package casper.ev.open.vehicle;

import android.app.Activity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import hmgapi.hook.MethodHook;
import hmgapi.hook.ModContext;
import java.lang.reflect.Member;
import java.lang.reflect.Method;
import java.util.WeakHashMap;

/* renamed from: casper.ev.open.vehicle.d, reason: case insensitive filesystem */
/* loaded from: classes.dex */
final class C0006d {
    static final int a = 1920;
    static final int b = 720;
    static final int c = 1080;
    static final int d = 180;
    static volatile boolean e = false;
    static int f = Integer.MIN_VALUE;
    static int g;
    static int h;
    static final WeakHashMap<View, Boolean> i = new WeakHashMap<>();

    private C0006d() {
    }

    static void a(Activity activity) {
        int identifier = activity.getResources().getIdentifier("surface", "id", activity.getPackageName());
        View findViewById = identifier == 0 ? null : activity.findViewById(identifier);
        if (findViewById != null) {
            WeakHashMap<View, Boolean> weakHashMap = i;
            if (weakHashMap.containsKey(findViewById)) {
                return;
            }
            weakHashMap.put(findViewById, Boolean.TRUE);
            findViewById.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserverOnGlobalLayoutListenerC0004c(findViewById));
            b(findViewById);
        }
    }

    static void b(View view) {
        Object parent = view.getParent();
        if ((parent instanceof View) && (view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) {
            View view2 = (View) parent;
            ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
            boolean z = !"0".equals(C0022l.b("persist.sys.evl.aafill")) && view2.getWidth() == a && view2.getHeight() == b;
            if (z && (marginLayoutParams.height != c || marginLayoutParams.topMargin != -180)) {
                if (!e) {
                    f = marginLayoutParams.height;
                    g = marginLayoutParams.topMargin;
                    h = marginLayoutParams.bottomMargin;
                }
                marginLayoutParams.height = c;
                marginLayoutParams.topMargin = -180;
                marginLayoutParams.bottomMargin = -180;
                view.setLayoutParams(marginLayoutParams);
                e = true;
                d("vehicle: Android Auto fills the screen (surface 1920x1080 at -180)");
                return;
            }
            if (z || !e || view2.getWidth() <= 0) {
                return;
            }
            int i2 = f;
            if (i2 != Integer.MIN_VALUE) {
                marginLayoutParams.height = i2;
                marginLayoutParams.topMargin = g;
                marginLayoutParams.bottomMargin = h;
            }
            view.setLayoutParams(marginLayoutParams);
            e = false;
            d("vehicle: Android Auto stock layout (parent " + view2.getWidth() + "x" + view2.getHeight() + ")");
        }
    }

    static void c(ClassLoader classLoader) throws Exception {
        Method method = Class.forName("hmgapi.hook.Bridge", false, C0006d.class.getClassLoader()).getMethod("hookMethod", Member.class, MethodHook.class);
        for (Method method2 : Class.forName("com.google.android.projection.sink.ui.MainActivity", false, classLoader).getDeclaredMethods()) {
            if ((method2.getName().equals("onCreate") || method2.getName().equals("onResume")) && method2.getReturnType() == Void.TYPE) {
                method.invoke(null, method2, new C0000a());
            }
        }
        for (Method method3 : Class.forName("com.google.android.projection.protocol.InputSource", false, classLoader).getDeclaredMethods()) {
            if (method3.getName().equals("sendTouchEvent") && method3.getParameterTypes().length == 1 && method3.getParameterTypes()[0] == MotionEvent.class) {
                method.invoke(null, method3, new C0002b());
            }
        }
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
}
