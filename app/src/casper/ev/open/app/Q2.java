package casper.ev.open.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/* loaded from: classes.dex */
final class Q2 extends View {
    static final String[] e = {"~30", "30~60", "60~90", "90~120", "120+"};

    /* renamed from: a, reason: collision with root package name */
    final Paint f66a;
    final Paint b;
    float[] c;
    final float d;

    Q2(Context context) {
        super(context);
        this.f66a = new Paint(1);
        Paint paint = new Paint(1);
        this.b = paint;
        this.d = context.getResources().getDisplayMetrics().density;
        paint.setTextAlign(Paint.Align.CENTER);
    }

    void a(String str) {
        float[] fArr = null;
        try {
            String[] split = str.replaceAll("[\\[\\] ]", "").split(",");
            float[] fArr2 = new float[split.length];
            float f = 0.0f;
            for (int i = 0; i < split.length; i++) {
                float max = Math.max(0.0f, Float.parseFloat(split[i]));
                fArr2[i] = max;
                f += max;
            }
            if (f > 0.0f) {
                fArr = fArr2;
            }
        } catch (Throwable unused) {
        }
        this.c = fArr;
        invalidate();
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        float f;
        float f2;
        float f3;
        float width = getWidth();
        float height = getHeight();
        int length = e.length;
        float f4 = this.d;
        float f5 = f4 * 16.0f;
        float f6 = (width - ((length - 1) * f5)) / length;
        float f7 = height - (26.0f * f4);
        float f8 = f7 - (f4 * 24.0f);
        int i = -1;
        if (this.c != null) {
            f = 0.0f;
            for (int i2 = 0; i2 < Math.min(length, this.c.length); i2++) {
                float f9 = this.c[i2];
                if (f9 > f) {
                    i = i2;
                    f = f9;
                }
            }
        } else {
            f = 0.0f;
        }
        float f10 = f6 / 2.0f;
        float min = Math.min(f10, this.d * 9.0f);
        int i3 = 0;
        while (i3 < length) {
            float f11 = i3 * (f6 + f5);
            float[] fArr = this.c;
            float f12 = (fArr == null || i3 >= fArr.length) ? 0.0f : fArr[i3];
            if (f <= 0.0f || f12 <= 0.0f) {
                f2 = f6;
                f3 = 4.0f * this.d;
            } else {
                f2 = f6;
                f3 = Math.max(this.d * 8.0f, (f8 * f12) / f);
            }
            float f13 = f3;
            this.f66a.setColor(i3 == i ? VehicleActivity.l7 : f12 > 0.0f ? (VehicleActivity.f7 & 16777215) | 1426063360 : VehicleActivity.F7);
            float f14 = f7 - f13;
            float f15 = height;
            canvas.drawRoundRect(new RectF(f11, f14, f11 + f2, f7), min, min, this.f66a);
            if (f12 > 0.0f) {
                this.b.setTextSize(this.d * 16.0f);
                this.b.setFakeBoldText(i3 == i);
                this.b.setColor(i3 == i ? VehicleActivity.f7 : VehicleActivity.g7);
                int round = Math.round(f12 / 60.0f);
                canvas.drawText(round > 0 ? round + "분" : "<1분", f11 + f10, f14 - (this.d * 7.0f), this.b);
            }
            this.b.setTextSize(this.d * 14.0f);
            this.b.setFakeBoldText(false);
            this.b.setColor(VehicleActivity.h7);
            canvas.drawText(e[i3], f11 + f10, f15 - (this.d * 6.0f), this.b);
            i3++;
            height = f15;
            f6 = f2;
        }
    }
}
