package casper.ev.open.app;

import android.content.Context;
import android.graphics.Paint;
import android.view.View;
import android.widget.TextView;
import java.util.Arrays;
import java.util.regex.Pattern;

/* renamed from: casper.ev.open.app.m, reason: case insensitive filesystem */
/* loaded from: classes.dex */
final class C0048m extends TextView {

    /* renamed from: a, reason: collision with root package name */
    float f144a;
    boolean b;
    final Paint c;
    String[] d;
    int e;
    String f;
    int g;
    String h;
    String i;
    String[] j;
    String k;

    C0048m(Context context) {
        super(context);
        this.f144a = -1.0f;
        this.c = new Paint(1);
        this.e = 2;
        this.f = " · ";
        this.g = 1;
    }

    static String e(String[] strArr, int i, int i2, String str) {
        StringBuilder sb = new StringBuilder();
        for (int i3 = i; i3 < i2; i3++) {
            if (i3 > i) {
                sb.append(str);
            }
            sb.append(strArr[i3]);
        }
        return sb.toString();
    }

    boolean a(String str) {
        if (str != null && str.length() != 0 && str.indexOf(10) < 0) {
            String str2 = "  ·  ";
            if (!str.contains("  ·  ")) {
                str2 = " · ";
                if (!str.contains(" · ")) {
                    str2 = " ";
                }
            }
            String[] split = str.split(Pattern.quote(str2));
            if (split.length >= 2 && split.length <= 12) {
                this.j = split;
                this.k = str2;
                return true;
            }
        }
        return false;
    }

    String[] b(String[] strArr, String str, int i, float[] fArr) {
        int length = strArr.length;
        int min = Math.min(i, length);
        int[] iArr = new int[min + 1];
        iArr[min] = length;
        for (int i2 = 1; i2 < min; i2++) {
            iArr[i2] = i2;
        }
        String[] strArr2 = null;
        float f = Float.MAX_VALUE;
        while (true) {
            String[] strArr3 = new String[min];
            float f2 = 0.0f;
            int i3 = 0;
            while (i3 < min) {
                int i4 = i3 + 1;
                String e = e(strArr, iArr[i3], iArr[i4], str);
                strArr3[i3] = e;
                f2 = Math.max(f2, this.c.measureText(e));
                i3 = i4;
            }
            if (f2 < f) {
                strArr2 = strArr3;
                f = f2;
            }
            int i5 = min - 1;
            while (i5 >= 1 && iArr[i5] == (length - min) + i5) {
                i5--;
            }
            if (i5 < 1) {
                fArr[0] = f;
                return strArr2;
            }
            iArr[i5] = iArr[i5] + 1;
            while (++i5 < min) {
                iArr[i5] = iArr[i5 - 1] + 1;
            }
        }
    }

    float c(int i) {
        CharSequence text = getText();
        if (i <= 0 || text == null || text.length() == 0) {
            return this.f144a;
        }
        String charSequence = text.toString();
        if (getMaxLines() > 1 && charSequence.indexOf(10) < 0) {
            return this.f144a;
        }
        this.c.set(getPaint());
        this.c.setTextSize(this.f144a);
        float f = 0.0f;
        for (String str : charSequence.split("\n")) {
            f = Math.max(f, this.c.measureText(str));
        }
        float f2 = i;
        if (f <= f2) {
            return this.f144a;
        }
        float f3 = this.f144a;
        return Math.max(0.7f * f3, ((f3 * f2) / f) * 0.98f);
    }

    void d(String[] strArr, String str, int i, int i2, int i3) {
        float f;
        String[] strArr2 = strArr;
        this.c.set(getPaint());
        this.c.setTextSize(this.f144a);
        float fontSpacing = this.c.getFontSpacing();
        float[] fArr = new float[1];
        String[] strArr3 = null;
        int i4 = 1;
        float f2 = 0.0f;
        int i5 = 1;
        while (i4 <= Math.min(i, strArr2.length)) {
            String[] b = b(strArr2, str, i4, fArr);
            float f3 = fArr[0];
            float f4 = i2;
            float f5 = f3 <= f4 ? this.f144a : 0.98f * ((this.f144a * f4) / f3);
            if (i3 > 0) {
                float f6 = this.f144a;
                f = Math.max(0.6f * f6, (f6 * i3) / (i4 * fontSpacing));
            } else {
                f = this.f144a;
            }
            float min = Math.min(f5, f);
            if (strArr3 == null || min > 1.04f * f2) {
                f2 = min;
                i5 = i4;
                strArr3 = b;
            }
            i4++;
            strArr2 = strArr;
        }
        for (int i6 = 0; i6 < 12; i6++) {
            this.c.setTextSize(f2);
            float f7 = 0.0f;
            for (String str2 : strArr3) {
                f7 = Math.max(f7, this.c.measureText(str2));
            }
            float f8 = i2;
            if (f7 <= f8) {
                break;
            }
            f2 *= Math.max(0.9f, (f8 / f7) * 0.99f);
        }
        StringBuilder sb = new StringBuilder();
        for (int i7 = 0; i7 < strArr3.length; i7++) {
            if (i7 > 0) {
                sb.append('\n');
            }
            sb.append(strArr3[i7]);
        }
        String sb2 = sb.toString();
        this.i = sb2;
        this.b = true;
        if (!sb2.contentEquals(getText())) {
            setText(this.i);
        }
        if (getMaxLines() != i5) {
            setMaxLines(i5);
        }
        if (Math.abs(f2 - getTextSize()) > 0.5f) {
            super.setTextSize(0, f2);
        }
        this.b = false;
    }

    void f(String[] strArr, int i) {
        String[] strArr2;
        if (strArr != null && (strArr2 = this.d) != null && this.e == i && Arrays.equals(strArr, strArr2) && getText().toString().equals(this.i)) {
            return;
        }
        if (strArr == null || strArr.length == 0) {
            strArr = null;
        }
        this.d = strArr;
        this.e = Math.max(1, i);
        this.f = " · ";
        if (this.d == null) {
            return;
        }
        this.b = true;
        setSingleLine(false);
        setHorizontallyScrolling(false);
        setEllipsize(null);
        setMaxLines(this.e);
        String[] strArr3 = this.d;
        setText(e(strArr3, 0, strArr3.length, this.f));
        this.b = false;
        requestLayout();
    }

    @Override // android.widget.TextView, android.view.View
    protected void onMeasure(int i, int i2) {
        boolean z;
        int i3;
        int mode = View.MeasureSpec.getMode(i);
        if (this.d != null || this.f144a <= 0.0f || mode == 0 || (i3 = this.g) < 2 || i3 > 4) {
            z = false;
        } else {
            String charSequence = getText().toString();
            if (!charSequence.equals(this.i)) {
                this.h = charSequence;
            }
            z = a(this.h);
            if (!z && this.i != null) {
                this.b = true;
                String str = this.h;
                if (str != null && !str.equals(charSequence)) {
                    setText(this.h);
                }
                setMaxLines(this.g);
                this.b = false;
                this.i = null;
            }
        }
        if ((this.d != null || z) && this.f144a > 0.0f && mode != 0) {
            int size = View.MeasureSpec.getMode(i2) == 0 ? 0 : (View.MeasureSpec.getSize(i2) - getCompoundPaddingTop()) - getCompoundPaddingBottom();
            int size2 = (View.MeasureSpec.getSize(i) - getCompoundPaddingLeft()) - getCompoundPaddingRight();
            String[] strArr = this.d;
            if (strArr != null) {
                d(strArr, this.f, this.e, size2, size);
            } else {
                d(this.j, this.k, this.g, size2, size);
            }
            super.onMeasure(i, i2);
            return;
        }
        if (this.f144a > 0.0f && mode != 0) {
            float c = c((View.MeasureSpec.getSize(i) - getCompoundPaddingLeft()) - getCompoundPaddingRight());
            if (Math.abs(c - getTextSize()) > 0.5f) {
                this.b = true;
                super.setTextSize(0, c);
                this.b = false;
            }
        }
        super.onMeasure(i, i2);
    }

    @Override // android.widget.TextView
    protected void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
        super.onTextChanged(charSequence, i, i2, i3);
        if (this.b) {
            return;
        }
        this.d = null;
        if (this.f144a > 0.0f) {
            requestLayout();
        }
    }

    @Override // android.widget.TextView
    public void setMaxLines(int i) {
        super.setMaxLines(i);
        if (this.b) {
            return;
        }
        this.g = i;
    }

    @Override // android.widget.TextView
    public void setTextSize(int i, float f) {
        super.setTextSize(i, f);
        if (this.b) {
            return;
        }
        this.f144a = getTextSize();
    }
}
