package casper.ev.open.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes.dex */
final class t2 extends View {

    /* renamed from: a, reason: collision with root package name */
    final Paint f174a;
    List b;

    t2(Context context) {
        super(context);
        this.f174a = new Paint(1);
        this.b = new ArrayList();
    }

    static int b(int i, int i2, float f) {
        return (int) (i + ((i2 - i) * f));
    }

    int a(float f, float f2, float f3) {
        if (f <= 0.008f + f2 && f3 - f2 >= 0.05f) {
            return VehicleActivity.n7;
        }
        float f4 = f3 > f2 ? (f - f2) / (f3 - f2) : 0.5f;
        return b(117, 212, f4) | (b(29, 127, f4) << 16) | (-16777216) | (b(158, 227, f4) << 8);
    }

    void c(List list) {
        this.b = list;
        invalidate();
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        int i;
        int i2;
        if (this.b.isEmpty()) {
            return;
        }
        int size = this.b.size();
        Iterator it = this.b.iterator();
        float f = 0.0f;
        float f2 = 99.0f;
        while (it.hasNext()) {
            float floatValue = ((Float) it.next()).floatValue();
            f = Math.max(f, floatValue);
            f2 = Math.min(f2, floatValue);
        }
        float width = getWidth();
        float height = getHeight();
        float f3 = height * 0.07f;
        float f4 = 0.03f * height;
        Paint paint = this.f174a;
        Paint.Style style = Paint.Style.FILL;
        paint.setStyle(style);
        this.f174a.setColor(-12958128);
        float f5 = 0.028f * width;
        float f6 = 0.3f * width;
        float f7 = f3 - (0.55f * f3);
        float f8 = f3 + 2.0f;
        canvas.drawRoundRect(new RectF(f6, f7, f6 + f5, f8), 3.0f, 3.0f, this.f174a);
        float f9 = 0.66f * width;
        canvas.drawRoundRect(new RectF(f9, f7, f5 + f9, f8), 3.0f, 3.0f, this.f174a);
        float f10 = 0.5f * f3;
        RectF rectF = new RectF(f10, f3, width - f10, height - (f3 * 0.6f));
        this.f174a.setColor(-14933464);
        canvas.drawRoundRect(rectF, f4, f4, this.f174a);
        this.f174a.setStyle(Paint.Style.STROKE);
        this.f174a.setStrokeWidth(Math.max(1.0f, 0.006f * height));
        this.f174a.setColor(-13748933);
        canvas.drawRoundRect(rectF, f4, f4, this.f174a);
        this.f174a.setStyle(style);
        float f11 = size > 40 ? 2 : 1;
        int ceil = (int) Math.ceil(size / f11);
        float width2 = rectF.left + (rectF.width() * 0.035f);
        float width3 = rectF.width() * 0.93f;
        float height2 = rectF.top + (rectF.height() * 0.12f);
        float height3 = rectF.height() * 0.78f;
        float f12 = 0.1f * height3;
        float f13 = (height3 - ((f11 - 1) * f12)) / f11;
        float f14 = 0.013f * width3;
        float f15 = (width3 - (((ceil - 1) / 14) * f14)) / ceil;
        float min = Math.min(f15, f13) * 0.18f;
        if (f - f2 >= 0.01f) {
            i2 = -1;
            int i3 = -1;
            for (int i4 = 0; i4 < size; i4++) {
                if (i2 < 0 && ((Float) this.b.get(i4)).floatValue() == f) {
                    i2 = i4;
                }
                if (i3 < 0 && ((Float) this.b.get(i4)).floatValue() == f2) {
                    i3 = i4;
                }
            }
            i = i3;
        } else {
            i = -1;
            i2 = -1;
        }
        int i5 = 0;
        while (i5 < size) {
            int i6 = size;
            float f16 = f14;
            float f17 = height;
            float f18 = ((i5 % ceil) * f15) + width2 + (((i5 % ceil) / 14) * f16);
            float f19 = ((i5 / ceil) * (f13 + f12)) + height2;
            this.f174a.setColor(a(((Float) this.b.get(i5)).floatValue(), f2, f));
            float f20 = f;
            float f21 = f2;
            RectF rectF2 = new RectF(f18 + (0.08f * f15), f19, f18 + (0.92f * f15), f19 + f13);
            canvas.drawRoundRect(rectF2, min, min, this.f174a);
            this.f174a.setColor(1308622847);
            float f22 = f13;
            RectF rectF3 = new RectF(rectF2.left + (rectF2.width() * 0.2f), (f13 * 0.07f) + f19, rectF2.right - (rectF2.width() * 0.2f), f19 + (0.13f * f13));
            float f23 = min * 0.6f;
            canvas.drawRoundRect(rectF3, f23, f23, this.f174a);
            if (i5 == i2 || i5 == i) {
                this.f174a.setStyle(Paint.Style.STROKE);
                this.f174a.setStrokeWidth(Math.max(2.0f, f17 * 0.012f));
                this.f174a.setColor(i5 == i2 ? -1 : VehicleActivity.n7);
                float strokeWidth = this.f174a.getStrokeWidth();
                canvas.drawRoundRect(new RectF(rectF2.left - strokeWidth, rectF2.top - strokeWidth, rectF2.right + strokeWidth, rectF2.bottom + strokeWidth), min, min, this.f174a);
                this.f174a.setStyle(Paint.Style.FILL);
            }
            i5++;
            size = i6;
            f14 = f16;
            height = f17;
            f2 = f21;
            f = f20;
            f13 = f22;
        }
    }
}
