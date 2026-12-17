package casper.ev.open.app;

import android.graphics.Rect;
import android.text.Layout;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

/* loaded from: classes.dex */
abstract class N0 {
    static void a(TextView textView, String str, int[] iArr) {
        CharSequence text = textView.getText();
        if (text == null || text.toString().trim().length() == 0) {
            return;
        }
        String replace = text.toString().replace('\n', '/');
        if (replace.length() > 40) {
            replace = replace.substring(0, 40);
        }
        Layout layout = textView.getLayout();
        int width = (textView.getWidth() - textView.getCompoundPaddingLeft()) - textView.getCompoundPaddingRight();
        int height = (textView.getHeight() - textView.getCompoundPaddingTop()) - textView.getCompoundPaddingBottom();
        if (layout != null) {
            int i = 0;
            while (true) {
                if (i >= layout.getLineCount()) {
                    break;
                }
                if (layout.getEllipsisCount(i) > 0) {
                    b(str, "ELLIPSIS", textView, replace, iArr);
                    break;
                }
                i++;
            }
            float f = 0.0f;
            for (int i2 = 0; i2 < layout.getLineCount(); i2++) {
                f = Math.max(f, layout.getLineWidth(i2));
            }
            if (f > width + 2 && layout.getEllipsisCount(0) == 0) {
                b(str, "OVERFLOW", textView, replace + " (" + ((int) f) + ">" + width + ")", iArr);
            }
            if (layout.getHeight() > height + 2) {
                b(str, "TALL", textView, replace + " (" + layout.getHeight() + ">" + height + ")", iArr);
            }
        }
        Rect rect = new Rect();
        if (textView.getGlobalVisibleRect(rect) && (rect.width() < textView.getWidth() - 2 || rect.height() < textView.getHeight() - 2)) {
            float width2 = layout == null ? textView.getWidth() : 0.0f;
            if (layout != null) {
                for (int i3 = 0; i3 < layout.getLineCount(); i3++) {
                    width2 = Math.max(width2, layout.getLineWidth(i3));
                }
            }
            int compoundPaddingLeft = ((int) width2) + textView.getCompoundPaddingLeft();
            int height2 = layout == null ? textView.getHeight() : layout.getHeight() + textView.getCompoundPaddingTop();
            if (rect.width() < Math.min(textView.getWidth(), compoundPaddingLeft) - 2 || rect.height() < Math.min(textView.getHeight(), height2) - 2) {
                b(str, "HIDDEN", textView, replace + " (" + rect.width() + "x" + rect.height() + " of " + textView.getWidth() + "x" + textView.getHeight() + ")", iArr);
            }
        }
        if (textView instanceof C0048m) {
            C0048m c0048m = (C0048m) textView;
            if (c0048m.f144a <= 0.0f || textView.getTextSize() >= c0048m.f144a * 0.75f) {
                return;
            }
            b(str, "SHRUNK", textView, replace + " (" + ((int) ((textView.getTextSize() * 100.0f) / c0048m.f144a)) + "%)", iArr);
        }
    }

    static void b(String str, String str2, TextView textView, String str3, int[] iArr) {
        iArr[0] = iArr[0] + 1;
        int[] iArr2 = new int[2];
        textView.getLocationOnScreen(iArr2);
        Log.i("EVL_AUDIT", str2 + " " + str + " @" + iArr2[0] + "," + iArr2[1] + " " + textView.getWidth() + "x" + textView.getHeight() + " \"" + str3 + "\"");
    }

    static int c(View view, String str) {
        int[] iArr = {0};
        d(view, str, iArr);
        Log.i("EVL_AUDIT", "DONE " + str + " " + iArr[0]);
        return iArr[0];
    }

    static void d(View view, String str, int[] iArr) {
        if (view.getVisibility() != 0 || view.getWidth() == 0 || view.getHeight() == 0) {
            return;
        }
        if (view instanceof TextView) {
            a((TextView) view, str, iArr);
        }
        if (view instanceof ViewGroup) {
            ViewGroup viewGroup = (ViewGroup) view;
            for (int i = 0; i < viewGroup.getChildCount(); i++) {
                d(viewGroup.getChildAt(i), str, iArr);
            }
        }
    }
}
