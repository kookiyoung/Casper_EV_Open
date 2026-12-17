package casper.ev.open.app;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;

/* loaded from: classes.dex */
final class u2 extends Drawable {

    /* renamed from: a, reason: collision with root package name */
    final Paint f178a;
    final Path b;
    final int c;
    final int d;
    final int e;
    float f;
    float g;
    float h;

    u2(int i, int i2, int i3, int i4) {
        Paint paint = new Paint(1);
        this.f178a = paint;
        this.b = new Path();
        this.c = i;
        this.d = i3;
        this.e = i4;
        paint.setColor(i2);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        setBounds(0, 0, i3, i4);
    }

    float a(float f) {
        return this.g + (f * this.f);
    }

    float b(float f) {
        return this.h + (f * this.f);
    }

    void c(Canvas canvas) {
        this.b.reset();
        this.b.moveTo(a(6.5f), b(12.8f));
        this.b.lineTo(a(4.2f), b(12.8f));
        this.b.quadTo(a(3.2f), b(12.6f), a(3.3f), b(11.0f));
        this.b.quadTo(a(3.4f), b(9.4f), a(6.0f), b(9.0f));
        this.b.lineTo(a(8.8f), b(8.6f));
        this.b.quadTo(a(11.0f), b(5.4f), a(15.0f), b(5.1f));
        this.b.lineTo(a(20.5f), b(5.0f));
        this.b.quadTo(a(25.5f), b(5.2f), a(28.0f), b(7.8f));
        this.b.quadTo(a(29.6f), b(9.4f), a(29.2f), b(11.4f));
        this.b.quadTo(a(29.0f), b(12.8f), a(27.5f), b(12.8f));
        this.b.lineTo(a(25.5f), b(12.8f));
        this.b.arcTo(f(24.0f, 12.8f, 1.5f), 0.0f, 180.0f);
        this.b.lineTo(a(9.5f), b(12.8f));
        this.b.arcTo(f(8.0f, 12.8f, 1.5f), 0.0f, 180.0f);
        i(1.0f);
        canvas.drawPath(this.b, this.f178a);
    }

    void d() {
        this.f178a.setStyle(Paint.Style.FILL);
    }

    @Override // android.graphics.drawable.Drawable
    public void draw(Canvas canvas) {
        u2 u2Var = this;
        Canvas canvas2 = canvas;
        Rect bounds = u2Var.getBounds();
        u2Var.f = Math.min(bounds.width() / 32.0f, bounds.height() / 20.0f);
        u2Var.g = bounds.exactCenterX() - (u2Var.f * 16.0f);
        u2Var.h = bounds.exactCenterY() - (u2Var.f * 10.0f);
        int i = u2Var.c;
        switch (i) {
            case 1:
            case 2:
            case 9:
                String str = i == 1 ? "A/C" : i == 2 ? "AUTO" : "OFF";
                u2Var.f178a.setStyle(Paint.Style.FILL_AND_STROKE);
                u2Var.f178a.setStrokeWidth(u2Var.f * 0.45f);
                u2Var.f178a.setTypeface(Typeface.DEFAULT);
                u2Var.f178a.setTextAlign(Paint.Align.CENTER);
                u2Var.f178a.setTextSize((u2Var.c == 2 ? 8.6f : 10.4f) * u2Var.f);
                Paint.FontMetrics fontMetrics = u2Var.f178a.getFontMetrics();
                canvas2.drawText(str, u2Var.a(16.0f), u2Var.b(10.0f) - ((fontMetrics.ascent + fontMetrics.descent) / 2.0f), u2Var.f178a);
                break;
            case 3:
                c(canvas);
                u2Var.b.reset();
                u2Var.b.moveTo(u2Var.a(20.6f), u2Var.b(7.4f));
                u2Var.b.quadTo(u2Var.a(12.2f), u2Var.b(7.0f), u2Var.a(12.2f), u2Var.b(9.2f));
                u2Var.b.quadTo(u2Var.a(12.2f), u2Var.b(11.1f), u2Var.a(15.6f), u2Var.b(11.1f));
                u2Var.b.lineTo(u2Var.a(19.6f), u2Var.b(11.1f));
                canvas2.drawPath(u2Var.b, u2Var.f178a);
                u2Var.j(canvas2, 22.4f, 11.1f, 0.0f, 3.0f, 1.6f);
                break;
            case 4:
                c(canvas);
                u2Var.b.reset();
                u2Var.b.moveTo(u2Var.a(5.2f), u2Var.b(2.2f));
                u2Var.b.quadTo(u2Var.a(13.4f), u2Var.b(8.8f), u2Var.a(21.0f), u2Var.b(9.4f));
                canvas2.drawPath(u2Var.b, u2Var.f178a);
                u2Var.j(canvas2, 23.8f, 9.6f, 4.0f, 3.0f, 1.6f);
                break;
            case 5:
                u2Var.i(1.0f);
                u2Var.b.reset();
                u2Var.b.moveTo(u2Var.a(8.5f), u2Var.b(4.0f));
                u2Var.b.quadTo(u2Var.a(16.0f), u2Var.b(0.4f), u2Var.a(23.5f), u2Var.b(4.0f));
                u2Var.b.lineTo(u2Var.a(21.3f), u2Var.b(12.4f));
                u2Var.b.quadTo(u2Var.a(16.0f), u2Var.b(11.0f), u2Var.a(10.7f), u2Var.b(12.4f));
                u2Var.b.close();
                canvas2.drawPath(u2Var.b, u2Var.f178a);
                for (int i2 = 0; i2 < 3; i2++) {
                    float f = (i2 * 2.8f) + 13.2f;
                    u2Var.k(canvas2, f, 4.6f, 9.5f, 16.0f, 1.0f);
                    u2Var = this;
                    canvas2 = canvas;
                    u2Var.e(canvas2, f, 4.2f, -90.0f, 1.6f);
                }
                break;
            case 6:
                u2Var.i(1.0f);
                canvas2.drawCircle(u2Var.a(21.8f), u2Var.b(3.4f), u2Var.f * 2.1f, u2Var.f178a);
                u2Var.i(1.6f);
                u2Var.b.reset();
                u2Var.b.moveTo(u2Var.a(20.9f), u2Var.b(7.0f));
                u2Var.b.lineTo(u2Var.a(18.4f), u2Var.b(12.8f));
                u2Var.b.lineTo(u2Var.a(12.4f), u2Var.b(12.8f));
                u2Var.b.lineTo(u2Var.a(10.4f), u2Var.b(17.0f));
                canvas2.drawPath(u2Var.b, u2Var.f178a);
                break;
            case 7:
                float[][] fArr = {new float[]{-130.0f, -38.0f}, new float[]{-8.0f, 84.0f}, new float[]{112.0f, 204.0f}};
                for (int i3 = 0; i3 < 3; i3++) {
                    float[] fArr2 = fArr[i3];
                    u2Var.i(1.15f);
                    u2Var.b.reset();
                    Path path = u2Var.b;
                    RectF f2 = u2Var.f(16.0f, 10.0f, 8.8f);
                    float f3 = fArr2[0];
                    path.arcTo(f2, f3, fArr2[1] - f3);
                    canvas2.drawPath(u2Var.b, u2Var.f178a);
                    double radians = Math.toRadians(fArr2[1] + 8.0f);
                    u2Var.j(canvas2, (((float) Math.cos(radians)) * 8.8f) + 16.0f, (((float) Math.sin(radians)) * 8.8f) + 10.0f, fArr2[1] + 8.0f + 90.0f, 2.2f, 1.4f);
                }
                u2Var.i(0.7f);
                u2Var.h(u2Var.g(-2.4f, 0.4f));
                canvas2.drawPath(u2Var.b, u2Var.f178a);
                canvas.drawLine(u2Var.a(15.2f), u2Var.b(13.2f), u2Var.a(15.2f), u2Var.b(16.4f), u2Var.f178a);
                u2Var.d();
                u2Var.h(u2Var.g(0.0f, 0.0f));
                canvas.drawPath(u2Var.b, u2Var.f178a);
                canvas.drawRect(u2Var.a(16.8f), u2Var.b(12.6f), u2Var.a(18.0f), u2Var.b(16.4f), u2Var.f178a);
                break;
            case 8:
                u2Var.i(1.0f);
                RectF rectF = new RectF(u2Var.a(10.0f), u2Var.b(3.0f), u2Var.a(22.0f), u2Var.b(11.6f));
                float f4 = u2Var.f;
                canvas2.drawRoundRect(rectF, f4 * 1.6f, f4 * 1.6f, u2Var.f178a);
                for (int i4 = 0; i4 < 3; i4++) {
                    float f5 = (i4 * 2.4f) + 13.6f;
                    u2Var.k(canvas2, f5, 6.2f, 10.4f, 16.4f, 0.9f);
                    u2Var = this;
                    canvas2 = canvas;
                    u2Var.e(canvas2, f5, 5.6f, -90.0f, 1.4f);
                }
                break;
        }
    }

    void e(Canvas canvas, float f, float f2, float f3, float f4) {
        this.b.reset();
        for (int i = -1; i <= 1; i += 2) {
            double radians = Math.toRadians(180.0f + f3 + (i * 38));
            float a2 = a((((float) Math.cos(radians)) * f4) + f);
            float b = b((((float) Math.sin(radians)) * f4) + f2);
            Path path = this.b;
            if (i < 0) {
                path.moveTo(a2, b);
                this.b.lineTo(a(f), b(f2));
            } else {
                path.lineTo(a2, b);
            }
        }
        canvas.drawPath(this.b, this.f178a);
    }

    RectF f(float f, float f2, float f3) {
        return new RectF(a(f - f3), b(f2 - f3), a(f + f3), b(f2 + f3));
    }

    float[] g(float f, float f2) {
        float f3 = 8.3f + f2;
        float f4 = f2 + 12.8f;
        return new float[]{17.4f + f, 3.4f + f2, 19.9f + f, f3, 18.6f + f, f3, 21.2f + f, f4, 13.6f + f, f4, 16.2f + f, f3, f + 14.9f, f3};
    }

    @Override // android.graphics.drawable.Drawable
    public int getIntrinsicHeight() {
        return this.e;
    }

    @Override // android.graphics.drawable.Drawable
    public int getIntrinsicWidth() {
        return this.d;
    }

    @Override // android.graphics.drawable.Drawable
    public int getOpacity() {
        return -3;
    }

    void h(float[] fArr) {
        this.b.reset();
        this.b.moveTo(a(fArr[0]), b(fArr[1]));
        for (int i = 2; i < fArr.length; i += 2) {
            this.b.lineTo(a(fArr[i]), b(fArr[i + 1]));
        }
        this.b.close();
    }

    void i(float f) {
        this.f178a.setStyle(Paint.Style.STROKE);
        this.f178a.setStrokeWidth(f * 1.35f * this.f);
    }

    void j(Canvas canvas, float f, float f2, float f3, float f4, float f5) {
        double d = f3;
        float cos = (float) Math.cos(Math.toRadians(d));
        float sin = (float) Math.sin(Math.toRadians(d));
        float f6 = f - (f4 * cos);
        float f7 = f2 - (f4 * sin);
        this.b.reset();
        this.b.moveTo(a(f), b(f2));
        float f8 = sin * f5;
        float f9 = f5 * cos;
        this.b.lineTo(a(f6 - f8), b(f7 + f9));
        this.b.lineTo(a(f6 + f8), b(f7 - f9));
        this.b.close();
        Paint.Style style = this.f178a.getStyle();
        d();
        canvas.drawPath(this.b, this.f178a);
        this.f178a.setStyle(style);
    }

    void k(Canvas canvas, float f, float f2, float f3, float f4, float f5) {
        this.b.reset();
        this.b.moveTo(a(f), b(f2));
        this.b.lineTo(a(f), b(f3));
        float f6 = (f4 - f3) / 2.0f;
        this.b.quadTo(a(f - f5), b((0.55f * f6) + f3), a(f), b(f3 + f6));
        this.b.quadTo(a(f5 + f), b(f3 + (f6 * 1.45f)), a(f), b(f4));
        canvas.drawPath(this.b, this.f178a);
    }

    @Override // android.graphics.drawable.Drawable
    public void setAlpha(int i) {
        this.f178a.setAlpha(i);
    }

    @Override // android.graphics.drawable.Drawable
    public void setColorFilter(ColorFilter colorFilter) {
        this.f178a.setColorFilter(colorFilter);
    }
}
