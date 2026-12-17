package casper.ev.open.app;

import android.content.Context;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.SweepGradient;
import android.graphics.Typeface;
import android.view.View;

/* renamed from: casper.ev.open.app.d, reason: case insensitive filesystem */
/* loaded from: classes.dex */
final class C0012d extends View {

    /* renamed from: a, reason: collision with root package name */
    final Paint f108a;
    final Paint b;
    final float c;
    float d;
    float e;
    boolean f;
    String g;
    String h;
    String i;
    String j;
    String k;
    Typeface l;
    Typeface m;

    C0012d(Context context, float f, Typeface typeface, Typeface typeface2) {
        super(context);
        this.f108a = new Paint(1);
        this.b = new Paint(1);
        this.d = -1.0f;
        this.e = 0.2f;
        this.g = "남은 시간";
        this.h = "—";
        this.i = "";
        this.j = "";
        this.k = "";
        this.c = f;
        this.l = typeface;
        this.m = typeface2;
        setLayerType(1, null);
    }

    float a(String str, float f, float f2) {
        this.b.setTextSize(f);
        float measureText = this.b.measureText(str);
        return (measureText <= f2 || measureText <= 0.0f) ? f : (f * f2) / measureText;
    }

    void b(boolean z, float f, String str, String str2, String str3, String str4) {
        this.f = z;
        this.d = f;
        this.h = str;
        this.i = str2;
        this.j = str3;
        this.k = str4;
        this.g = z ? "남은 시간" : "유틸리티";
        invalidate();
    }

    float c(float f) {
        return f * this.c * getResources().getDisplayMetrics().scaledDensity;
    }

    /* JADX WARN: Removed duplicated region for block: B:18:0x02d5  */
    /* JADX WARN: Removed duplicated region for block: B:21:0x032c  */
    /* JADX WARN: Removed duplicated region for block: B:25:0x02d8  */
    @Override // android.view.View
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    protected void onDraw(Canvas canvas) {
        Canvas canvas2;
        float f;
        float width = getWidth();
        float height = getHeight();
        float min = Math.min(0.38f * width, height * 0.42f);
        float f2 = width / 2.0f;
        float f3 = (height * 0.5f) + (0.06f * min);
        float f4 = min * 0.11f;
        RectF rectF = new RectF(f2 - min, f3 - min, f2 + min, f3 + min);
        this.f108a.setStyle(Paint.Style.STROKE);
        this.f108a.setStrokeCap(Paint.Cap.ROUND);
        this.f108a.setStrokeWidth(f4);
        this.f108a.setColor(AbstractC0020f.j);
        this.f108a.setShader(null);
        this.f108a.setMaskFilter(null);
        canvas.drawArc(rectF, 135.0f, 270.0f, false, this.f108a);
        this.f108a.setStrokeWidth(Math.max(1.0f, f4 * 0.1f));
        this.f108a.setStrokeCap(Paint.Cap.BUTT);
        this.f108a.setColor(AbstractC0020f.k);
        int i = 0;
        while (i <= 54) {
            double d = i * 270;
            Double.isNaN(d);
            double radians = Math.toRadians((d / 54.0d) + 135.0d);
            float f5 = min - (1.9f * f4);
            float f6 = min - ((i % 6 == 0 ? 1.3f : 1.6f) * f4);
            canvas.drawLine((((float) Math.cos(radians)) * f5) + f2, (f5 * ((float) Math.sin(radians))) + f3, (((float) Math.cos(radians)) * f6) + f2, f3 + (f6 * ((float) Math.sin(radians))), this.f108a);
            i++;
            min = min;
        }
        float f7 = min;
        if (this.f) {
            float f8 = this.d;
            if (f8 > 0.0f) {
                float min2 = Math.min(1.0f, f8) * 270.0f;
                SweepGradient sweepGradient = new SweepGradient(f2, f3, new int[]{AbstractC0020f.e, AbstractC0020f.d, AbstractC0020f.e}, new float[]{0.0f, 0.75f, 1.0f});
                Matrix matrix = new Matrix();
                matrix.setRotate(135.0f, f2, f3);
                sweepGradient.setLocalMatrix(matrix);
                this.f108a.setStrokeCap(Paint.Cap.ROUND);
                this.f108a.setShader(sweepGradient);
                this.f108a.setStrokeWidth(1.8f * f4);
                this.f108a.setAlpha(110);
                Paint paint = this.f108a;
                BlurMaskFilter.Blur blur = BlurMaskFilter.Blur.NORMAL;
                paint.setMaskFilter(new BlurMaskFilter(f4, blur));
                f = 135.0f;
                canvas.drawArc(rectF, 135.0f, min2, false, this.f108a);
                this.f108a.setMaskFilter(null);
                this.f108a.setAlpha(255);
                this.f108a.setStrokeWidth(f4);
                canvas2 = canvas;
                canvas2.drawArc(rectF, 135.0f, min2, false, this.f108a);
                this.f108a.setShader(null);
                double radians2 = Math.toRadians(min2 + 135.0f);
                float cos = (((float) Math.cos(radians2)) * f7) + f2;
                float sin = (((float) Math.sin(radians2)) * f7) + f3;
                this.f108a.setStyle(Paint.Style.FILL);
                this.f108a.setColor(AbstractC0020f.q);
                this.f108a.setMaskFilter(new BlurMaskFilter(0.9f * f4, blur));
                canvas2.drawCircle(cos, sin, 1.1f * f4, this.f108a);
                this.f108a.setMaskFilter(null);
                this.f108a.setColor(-1);
                canvas2.drawCircle(cos, sin, 0.55f * f4, this.f108a);
                double radians3 = Math.toRadians((this.e * 270.0f) + f);
                this.f108a.setStyle(Paint.Style.STROKE);
                this.f108a.setStrokeCap(Paint.Cap.ROUND);
                this.f108a.setStrokeWidth(0.28f * f4);
                this.f108a.setColor(AbstractC0020f.f);
                float f9 = f7 - f4;
                float f10 = f7 + f4;
                canvas2.drawLine((((float) Math.cos(radians3)) * f9) + f2, (f9 * ((float) Math.sin(radians3))) + f3, (((float) Math.cos(radians3)) * f10) + f2, (f10 * ((float) Math.sin(radians3))) + f3, this.f108a);
                this.b.setTextAlign(Paint.Align.CENTER);
                this.b.setTypeface(this.l);
                this.b.setColor(AbstractC0020f.f);
                this.b.setTextSize(c(12.0f));
                float f11 = f7 + (2.4f * f4);
                canvas2.drawText("20%", f2 + (((float) Math.cos(radians3)) * f11), (f11 * ((float) Math.sin(radians3))) + f3 + (this.b.getTextSize() * 0.35f), this.b);
                float f12 = (f7 - (2.2f * f4)) * 2.0f;
                this.b.setTypeface(null);
                this.b.setColor(AbstractC0020f.d);
                this.b.setTextSize(Math.min(c(14.0f), f4));
                canvas2.drawText(this.g, f2, f3 - (f7 * 0.42f), this.b);
                this.b.setTypeface(this.m);
                this.b.setColor(AbstractC0020f.f116a);
                this.b.setTextSize(a(this.h, Math.min(c(!this.f ? 34.0f : 30.0f), 0.25f * f7), f12));
                canvas2.drawText(this.h, f2, f3 - (f7 * 0.1f), this.b);
                this.b.setTypeface(null);
                this.b.setColor(AbstractC0020f.b);
                this.b.setTextSize(a(this.i, Math.min(c(14.0f), f4), f12));
                canvas2.drawText(this.i, f2, (f7 * 0.14f) + f3, this.b);
                if (this.j.length() > 0) {
                    this.b.setTypeface(this.l);
                    this.b.setColor(AbstractC0020f.e);
                    this.b.setTextSize(Math.min(c(26.0f), f7 * 0.21f));
                    canvas2.drawText(this.j, f2, (f7 * 0.46f) + f3, this.b);
                }
                this.b.setTypeface(null);
                this.b.setColor(AbstractC0020f.c);
                this.b.setTextSize(a(this.k, Math.min(c(12.0f), f7 * 0.095f), f7 * 1.25f));
                canvas2.drawText(this.k, f2, f3 + (f7 * 0.88f), this.b);
            }
        }
        canvas2 = canvas;
        f = 135.0f;
        double radians32 = Math.toRadians((this.e * 270.0f) + f);
        this.f108a.setStyle(Paint.Style.STROKE);
        this.f108a.setStrokeCap(Paint.Cap.ROUND);
        this.f108a.setStrokeWidth(0.28f * f4);
        this.f108a.setColor(AbstractC0020f.f);
        float f92 = f7 - f4;
        float f102 = f7 + f4;
        canvas2.drawLine((((float) Math.cos(radians32)) * f92) + f2, (f92 * ((float) Math.sin(radians32))) + f3, (((float) Math.cos(radians32)) * f102) + f2, (f102 * ((float) Math.sin(radians32))) + f3, this.f108a);
        this.b.setTextAlign(Paint.Align.CENTER);
        this.b.setTypeface(this.l);
        this.b.setColor(AbstractC0020f.f);
        this.b.setTextSize(c(12.0f));
        float f112 = f7 + (2.4f * f4);
        canvas2.drawText("20%", f2 + (((float) Math.cos(radians32)) * f112), (f112 * ((float) Math.sin(radians32))) + f3 + (this.b.getTextSize() * 0.35f), this.b);
        float f122 = (f7 - (2.2f * f4)) * 2.0f;
        this.b.setTypeface(null);
        this.b.setColor(AbstractC0020f.d);
        this.b.setTextSize(Math.min(c(14.0f), f4));
        canvas2.drawText(this.g, f2, f3 - (f7 * 0.42f), this.b);
        this.b.setTypeface(this.m);
        this.b.setColor(AbstractC0020f.f116a);
        this.b.setTextSize(a(this.h, Math.min(c(!this.f ? 34.0f : 30.0f), 0.25f * f7), f122));
        canvas2.drawText(this.h, f2, f3 - (f7 * 0.1f), this.b);
        this.b.setTypeface(null);
        this.b.setColor(AbstractC0020f.b);
        this.b.setTextSize(a(this.i, Math.min(c(14.0f), f4), f122));
        canvas2.drawText(this.i, f2, (f7 * 0.14f) + f3, this.b);
        if (this.j.length() > 0) {
        }
        this.b.setTypeface(null);
        this.b.setColor(AbstractC0020f.c);
        this.b.setTextSize(a(this.k, Math.min(c(12.0f), f7 * 0.095f), f7 * 1.25f));
        canvas2.drawText(this.k, f2, f3 + (f7 * 0.88f), this.b);
    }
}
