package casper.ev.open.vehicle;

import android.app.Dialog;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import hmgapi.hook.MethodHook;
import hmgapi.hook.ModContext;
import java.io.BufferedReader;
import java.io.FileReader;
import java.lang.reflect.Member;

/* loaded from: classes.dex */
final class U {
    static final String a = "com.daudio.app.phoneprojection";
    static final String b = "/data/data/casper.ev.open.app/files/skip.conf";
    static boolean c;

    private U() {
    }

    static void a(Dialog dialog) {
        Button b2;
        try {
            if (dialog.isShowing() && dialog.getWindow() != null && e()) {
                View decorView = dialog.getWindow().getDecorView();
                if (c(decorView, "CarPlay는 iPhone의 기능") && (b2 = b(decorView, "확인")) != null) {
                    b2.performClick();
                    ModContext modContext = Entry.t;
                    if (modContext != null) {
                        modContext.log("vehicle: stock CarPlay notice confirmed (skip setting on)");
                    }
                }
            }
        } catch (Throwable unused) {
        }
    }

    static Button b(View view, String str) {
        if (view instanceof Button) {
            Button button = (Button) view;
            if (str.equals(String.valueOf(button.getText()).trim()) && view.isShown()) {
                return button;
            }
        }
        if (!(view instanceof ViewGroup)) {
            return null;
        }
        ViewGroup viewGroup = (ViewGroup) view;
        for (int i = 0; i < viewGroup.getChildCount(); i++) {
            Button b2 = b(viewGroup.getChildAt(i), str);
            if (b2 != null) {
                return b2;
            }
        }
        return null;
    }

    static boolean c(View view, String str) {
        if ((view instanceof TextView) && String.valueOf(((TextView) view).getText()).contains(str)) {
            return true;
        }
        if (view instanceof ViewGroup) {
            ViewGroup viewGroup = (ViewGroup) view;
            for (int i = 0; i < viewGroup.getChildCount(); i++) {
                if (c(viewGroup.getChildAt(i), str)) {
                    return true;
                }
            }
        }
        return false;
    }

    static void d() throws Exception {
        if (c) {
            return;
        }
        c = true;
        Class.forName("hmgapi.hook.Bridge", false, U.class.getClassLoader()).getMethod("hookMethod", Member.class, MethodHook.class).invoke(null, Dialog.class.getDeclaredMethod("show", null), new T());
    }

    static boolean e() {
        try {
            BufferedReader bufferedReader = new BufferedReader(new FileReader(b));
            while (true) {
                boolean z = true;
                while (true) {
                    String readLine = bufferedReader.readLine();
                    if (readLine == null) {
                        bufferedReader.close();
                        return z;
                    }
                    String trim = readLine.trim();
                    if (trim.equals("skip=0")) {
                        z = false;
                    } else if (trim.equals("skip=1")) {
                        break;
                    }
                }
            }
        } catch (Throwable unused) {
            return true;
        }
    }
}
