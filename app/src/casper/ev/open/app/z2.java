package casper.ev.open.app;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

/* loaded from: classes.dex */
final class z2 extends Drawable {
    static int n;
    final int b;
    final int c;
    final float d;
    final Paint h;
    final Path i;
    float j;
    float k;
    float l;
    Canvas m;

    /* renamed from: a, reason: collision with root package name */
    int f198a = -1;
    int e = 0;
    int f = 0;
    int g = 255;

    z2(int i, int i2, float f) {
        Paint paint = new Paint(1);
        this.h = paint;
        this.i = new Path();
        this.b = i;
        this.c = i2;
        this.d = f;
        paint.setColor(i2);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStrokeWidth(f);
    }

    Path a() {
        return new Path();
    }

    void b(Path path, float f, float f2, float f3) {
        path.addCircle(l(f), m(f2), f3 * this.j, Path.Direction.CW);
    }

    void c(Canvas canvas, float f, float f2, float f3, float f4) {
        canvas.drawLine(l(f), m(f2), l(f3), m(f4), this.h);
    }

    void d(int i, Paint.Style style, float f) {
        this.h.setColor(i);
        this.h.setAlpha(((i >>> 24) * this.g) / 255);
        this.h.setStyle(style);
        this.h.setStrokeWidth(f);
        boolean z = n == 2;
        this.h.setStrokeCap(z ? Paint.Cap.SQUARE : Paint.Cap.ROUND);
        this.h.setStrokeJoin(z ? Paint.Join.MITER : Paint.Join.ROUND);
    }

    @Override // android.graphics.drawable.Drawable
    public void draw(Canvas canvas) {
        float f;
        Rect bounds = getBounds();
        float min = Math.min(bounds.width(), bounds.height());
        int i = this.e;
        float f2 = 1.0f;
        if (i != 0) {
            d(i, Paint.Style.FILL, this.d);
            int i2 = bounds.left;
            int i3 = bounds.top;
            RectF rectF = new RectF(i2, i3, i2 + min, i3 + min);
            float f3 = 0.3f * min;
            canvas.drawRoundRect(rectF, f3, f3, this.h);
            f = 0.62f;
        } else {
            f = 1.0f;
        }
        int i4 = this.f;
        if (i4 != 0) {
            d((i4 & 16777215) | 603979776, Paint.Style.FILL, this.d);
            float f4 = min / 2.0f;
            canvas.drawCircle(bounds.left + f4, bounds.top + f4, f4 - this.d, this.h);
            d(this.f, Paint.Style.STROKE, Math.max(1.0f, this.d * 0.7f));
            canvas.drawCircle(bounds.left + f4, bounds.top + f4, f4 - this.d, this.h);
            f = 0.58f;
        }
        this.j = (min * f) / 24.0f;
        float f5 = (min * (1.0f - f)) / 2.0f;
        this.k = bounds.left + f5;
        this.l = bounds.top + f5;
        if (n < 2 || !j(canvas)) {
            int i5 = n;
            if (i5 == 0) {
                f2 = 0.7f;
            } else if (i5 == 2) {
                f2 = 1.12f;
            } else if (i5 == 3) {
                f2 = this.e != 0 ? 1.05f : 1.45f;
            } else if (this.f != 0) {
                f2 = 0.85f;
            }
            if (i5 == 1 && this.f == 0) {
                d((this.c & 16777215) | 939524096, Paint.Style.FILL, this.d);
                i(canvas);
            }
            d(this.c, Paint.Style.STROKE, this.d * f2);
            i(canvas);
        }
    }

    void e(Path path, float... fArr) {
        path.moveTo(l(fArr[0]), m(fArr[1]));
        for (int i = 2; i < fArr.length; i += 2) {
            path.lineTo(l(fArr[i]), m(fArr[i + 1]));
        }
        path.close();
    }

    void f(Canvas canvas, boolean z, float... fArr) {
        this.i.reset();
        this.i.moveTo(l(fArr[0]), m(fArr[1]));
        for (int i = 2; i < fArr.length; i += 2) {
            this.i.lineTo(l(fArr[i]), m(fArr[i + 1]));
        }
        if (z) {
            this.i.close();
        }
        canvas.drawPath(this.i, this.h);
    }

    RectF g(float f, float f2, float f3, float f4) {
        return new RectF(l(f), m(f2), l(f3), m(f4));
    }

    @Override // android.graphics.drawable.Drawable
    public int getIntrinsicHeight() {
        return this.f198a;
    }

    @Override // android.graphics.drawable.Drawable
    public int getIntrinsicWidth() {
        return this.f198a;
    }

    @Override // android.graphics.drawable.Drawable
    public int getOpacity() {
        return -3;
    }

    void h(Path path, float f, float f2, float f3, float f4, float f5) {
        RectF rectF = new RectF(l(f), m(f2), l(f3), m(f4));
        float f6 = this.j;
        path.addRoundRect(rectF, f5 * f6, f5 * f6, Path.Direction.CW);
    }

    void i(Canvas canvas) {
        float f = 7.5f;
        float f2 = 5.0f;
        switch (this.b) {
            case 1:
                this.i.reset();
                this.i.moveTo(l(4.0f), m(10.5f));
                this.i.lineTo(l(12.0f), m(4.0f));
                this.i.lineTo(l(20.0f), m(10.5f));
                this.i.lineTo(l(20.0f), m(19.0f));
                this.i.quadTo(l(20.0f), m(20.0f), l(19.0f), m(20.0f));
                this.i.lineTo(l(14.5f), m(20.0f));
                this.i.lineTo(l(14.5f), m(15.0f));
                this.i.lineTo(l(9.5f), m(15.0f));
                this.i.lineTo(l(9.5f), m(20.0f));
                this.i.lineTo(l(5.0f), m(20.0f));
                this.i.quadTo(l(4.0f), m(20.0f), l(4.0f), m(19.0f));
                this.i.close();
                canvas.drawPath(this.i, this.h);
                break;
            case 2:
                f(canvas, true, 3.0f, 17.0f, 3.0f, 12.0f, 6.0f, 11.0f, 8.0f, 6.5f, 16.0f, 6.5f, 18.0f, 11.0f, 21.0f, 12.0f, 21.0f, 17.0f);
                c(canvas, 6.0f, 11.0f, 18.0f, 11.0f);
                canvas.drawCircle(l(7.5f), m(17.0f), this.j * 2.0f, this.h);
                canvas.drawCircle(l(16.5f), m(17.0f), this.j * 2.0f, this.h);
                break;
            case 3:
            case 10:
                RectF g = g(2.5f, 7.0f, 18.5f, 17.0f);
                float f3 = this.j;
                canvas.drawRoundRect(g, f3 * 2.0f, f3 * 2.0f, this.h);
                c(canvas, 21.0f, 10.5f, 21.0f, 13.5f);
                if (this.b == 3) {
                    f(canvas, false, 11.5f, 8.5f, 8.5f, 12.5f, 12.5f, 12.5f, 9.5f, 15.5f);
                    break;
                } else {
                    c(canvas, 6.0f, 10.0f, 6.0f, 14.0f);
                    c(canvas, 9.5f, 10.0f, 9.5f, 14.0f);
                    c(canvas, 13.0f, 10.0f, 13.0f, 14.0f);
                    break;
                }
            case 4:
                c(canvas, 6.0f, 6.0f, 18.0f, 18.0f);
                c(canvas, 18.0f, 6.0f, 6.0f, 18.0f);
                break;
            case 5:
                this.i.reset();
                Path path = this.i;
                float l = l(12.0f);
                float m = m(12.0f);
                float f4 = this.j * 8.5f;
                Path.Direction direction = Path.Direction.CW;
                path.addCircle(l, m, f4, direction);
                Path path2 = new Path();
                path2.addCircle(l(17.0f), m(7.5f), this.j * 7.0f, direction);
                this.i.op(path2, Path.Op.DIFFERENCE);
                canvas.drawPath(this.i, this.h);
                break;
            case 6:
                f(canvas, false, 4.0f, 19.5f, 12.0f, 6.0f, 20.0f, 19.5f);
                c(canvas, 10.6f, 3.5f, 12.0f, 6.0f);
                c(canvas, 13.4f, 3.5f, 12.0f, 6.0f);
                f(canvas, false, 8.5f, 19.5f, 12.0f, 11.5f, 15.5f, 19.5f);
                c(canvas, 2.5f, 19.5f, 21.5f, 19.5f);
                break;
            case 7:
                canvas.drawCircle(l(12.0f), m(12.0f), this.j * 9.0f, this.h);
                canvas.drawCircle(l(12.0f), m(12.0f), this.j * 2.2f, this.h);
                c(canvas, 12.0f, 14.2f, 12.0f, 21.0f);
                c(canvas, 9.8f, 11.6f, 3.2f, 10.4f);
                c(canvas, 14.2f, 11.6f, 20.8f, 10.4f);
                break;
            case 8:
                RectF g2 = g(4.0f, 12.0f, 8.0f, 20.0f);
                float f5 = this.j;
                canvas.drawRoundRect(g2, f5, f5, this.h);
                RectF g3 = g(10.0f, 5.0f, 14.0f, 20.0f);
                float f6 = this.j;
                canvas.drawRoundRect(g3, f6, f6, this.h);
                RectF g4 = g(16.0f, 9.0f, 20.0f, 20.0f);
                float f7 = this.j;
                canvas.drawRoundRect(g4, f7, f7, this.h);
                break;
            case 9:
                canvas.drawCircle(l(12.0f), m(12.0f), this.j * 3.0f, this.h);
                canvas.drawCircle(l(12.0f), m(12.0f), this.j * 6.8f, this.h);
                for (int i = 0; i < 8; i++) {
                    double d = i;
                    Double.isNaN(d);
                    double d2 = d * 0.7853981633974483d;
                    c(canvas, (((float) Math.cos(d2)) * 6.8f) + 12.0f, (((float) Math.sin(d2)) * 6.8f) + 12.0f, (((float) Math.cos(d2)) * 9.5f) + 12.0f, (((float) Math.sin(d2)) * 9.5f) + 12.0f);
                }
                break;
            case 11:
                for (int i2 = 0; i2 < 3; i2++) {
                    double d3 = i2;
                    Double.isNaN(d3);
                    double d4 = (d3 * 1.0471975511965976d) + 1.5707963267948966d;
                    float cos = ((float) Math.cos(d4)) * 9.0f;
                    float sin = ((float) Math.sin(d4)) * 9.0f;
                    c(canvas, 12.0f - cos, 12.0f - sin, cos + 12.0f, sin + 12.0f);
                }
                break;
            case 12:
                this.i.reset();
                this.i.moveTo(l(7.75f), m(4.5f));
                this.i.lineTo(l(16.25f), m(4.5f));
                this.i.cubicTo(l(16.7f), m(4.5f), l(17.1f), m(4.8f), l(17.2f), m(5.25f));
                this.i.lineTo(l(18.25f), m(9.5f));
                this.i.lineTo(l(19.0f), m(9.5f));
                this.i.arcTo(g(17.0f, 9.5f, 21.0f, 13.5f), 270.0f, 90.0f);
                this.i.lineTo(l(21.0f), m(17.0f));
                this.i.arcTo(g(19.0f, 16.0f, 21.0f, 18.0f), 0.0f, 90.0f);
                this.i.lineTo(l(4.0f), m(18.0f));
                this.i.arcTo(g(3.0f, 16.0f, 5.0f, 18.0f), 90.0f, 90.0f);
                this.i.lineTo(l(3.0f), m(11.5f));
                this.i.arcTo(g(3.0f, 9.5f, 7.0f, 13.5f), 180.0f, 90.0f);
                this.i.lineTo(l(5.75f), m(9.5f));
                this.i.lineTo(l(6.8f), m(5.25f));
                this.i.cubicTo(l(6.9f), m(4.8f), l(7.3f), m(4.5f), l(7.75f), m(4.5f));
                this.i.close();
                canvas.drawPath(this.i, this.h);
                c(canvas, 5.75f, 9.5f, 18.25f, 9.5f);
                canvas.drawCircle(l(7.0f), m(14.0f), this.j * 1.5f, this.h);
                canvas.drawCircle(l(17.0f), m(14.0f), 1.5f * this.j, this.h);
                c(canvas, 5.0f, 18.0f, 5.0f, 19.75f);
                c(canvas, 19.0f, 18.0f, 19.0f, 19.75f);
                break;
            case 13:
                this.i.reset();
                this.i.moveTo(l(2.5f), m(15.0f));
                this.i.lineTo(l(2.5f), m(12.25f));
                this.i.cubicTo(l(2.5f), m(11.35f), l(3.1f), m(10.6f), l(3.95f), m(10.35f));
                this.i.lineTo(l(5.75f), m(9.85f));
                this.i.lineTo(l(7.55f), m(6.05f));
                this.i.cubicTo(l(7.85f), m(5.4f), l(8.5f), m(5.0f), l(9.2f), m(5.0f));
                this.i.lineTo(l(16.3f), m(5.0f));
                this.i.cubicTo(l(17.0f), m(5.0f), l(17.6f), m(5.4f), l(17.9f), m(6.0f));
                this.i.lineTo(l(19.75f), m(9.8f));
                this.i.cubicTo(l(20.2f), m(10.65f), l(20.5f), m(11.6f), l(20.5f), m(12.6f));
                this.i.lineTo(l(20.5f), m(15.0f));
                canvas.drawPath(this.i, this.h);
                canvas.drawCircle(l(6.5f), m(17.0f), 2.0f * this.j, this.h);
                canvas.drawCircle(l(17.5f), m(17.0f), 2.0f * this.j, this.h);
                this.h.setStyle(Paint.Style.FILL);
                RectF g5 = g(8.75f, 13.25f, 15.25f, 16.0f);
                float f8 = this.j;
                canvas.drawRoundRect(g5, 0.75f * f8, 0.75f * f8, this.h);
                this.h.setStyle(Paint.Style.STROKE);
                break;
            case 14:
                this.i.reset();
                this.i.moveTo(l(14.0f), m(4.0f));
                this.i.lineTo(l(18.0f), m(4.0f));
                this.i.quadTo(l(20.0f), m(4.0f), l(20.0f), m(6.0f));
                this.i.lineTo(l(20.0f), m(18.0f));
                this.i.quadTo(l(20.0f), m(20.0f), l(18.0f), m(20.0f));
                this.i.lineTo(l(14.0f), m(20.0f));
                canvas.drawPath(this.i, this.h);
                f(canvas, false, 10.0f, 8.0f, 6.0f, 12.0f, 10.0f, 16.0f);
                c(canvas, 6.0f, 12.0f, 15.0f, 12.0f);
                break;
            case 15:
                this.i.reset();
                this.i.moveTo(l(9.785f), m(6.0f));
                this.i.lineTo(l(18.0f), m(14.215f));
                this.i.lineTo(l(15.946f), m(16.269f));
                this.i.arcTo(g(6.0285f, 6.3515f, 17.6485f, 17.9715f), 45.0f, 180.0f);
                this.i.close();
                canvas.drawPath(this.i, this.h);
                c(canvas, 4.0f, 20.0f, 7.5f, 16.5f);
                c(canvas, 15.0f, 4.0f, 11.5f, 7.5f);
                c(canvas, 20.0f, 9.0f, 16.5f, 12.5f);
                break;
            case 16:
                this.i.reset();
                this.i.moveTo(l(7.0f), m(12.0f));
                this.i.lineTo(l(12.0f), m(17.0f));
                this.i.lineTo(l(10.5f), m(18.5f));
                this.i.arcTo(g(4.4639997f, 12.464f, 11.536f, 19.536f), 45.0f, 180.0f);
                this.i.close();
                this.i.moveTo(l(17.0f), m(12.0f));
                this.i.lineTo(l(12.0f), m(7.0f));
                this.i.lineTo(l(13.5f), m(5.5f));
                this.i.arcTo(g(12.464f, 4.4639997f, 19.536f, 11.536f), 225.0f, 180.0f);
                this.i.close();
                canvas.drawPath(this.i, this.h);
                c(canvas, 3.0f, 21.0f, 5.5f, 18.5f);
                c(canvas, 18.5f, 5.5f, 21.0f, 3.0f);
                c(canvas, 10.0f, 11.0f, 8.0f, 13.0f);
                c(canvas, 13.0f, 14.0f, 11.0f, 16.0f);
                break;
            case 17:
                RectF g6 = g(3.0f, 4.0f, 9.0f, 10.0f);
                float f9 = this.j;
                canvas.drawRoundRect(g6, f9, f9, this.h);
                RectF g7 = g(3.0f, 14.0f, 9.0f, 20.0f);
                float f10 = this.j;
                canvas.drawRoundRect(g7, f10, f10, this.h);
                c(canvas, 13.0f, 5.0f, 21.0f, 5.0f);
                c(canvas, 13.0f, 9.0f, 18.0f, 9.0f);
                c(canvas, 13.0f, 15.0f, 21.0f, 15.0f);
                c(canvas, 13.0f, 19.0f, 18.0f, 19.0f);
                break;
            case 18:
                RectF g8 = g(4.0f, 4.0f, 10.0f, 12.0f);
                float f11 = this.j;
                canvas.drawRoundRect(g8, f11, f11, this.h);
                RectF g9 = g(4.0f, 16.0f, 10.0f, 20.0f);
                float f12 = this.j;
                canvas.drawRoundRect(g9, f12, f12, this.h);
                RectF g10 = g(14.0f, 12.0f, 20.0f, 20.0f);
                float f13 = this.j;
                canvas.drawRoundRect(g10, f13, f13, this.h);
                RectF g11 = g(14.0f, 4.0f, 20.0f, 8.0f);
                float f14 = this.j;
                canvas.drawRoundRect(g11, f14, f14, this.h);
                break;
            case 19:
                RectF g12 = g(3.0f, 7.5f, 21.0f, 19.0f);
                float f15 = this.j;
                canvas.drawRoundRect(g12, f15 * 2.0f, f15 * 2.0f, this.h);
                c(canvas, 6.5f, 5.0f, 9.5f, 5.0f);
                c(canvas, 6.5f, 5.0f, 6.5f, 7.5f);
                c(canvas, 9.5f, 5.0f, 9.5f, 7.5f);
                c(canvas, 14.5f, 5.0f, 17.5f, 5.0f);
                c(canvas, 14.5f, 5.0f, 14.5f, 7.5f);
                c(canvas, 17.5f, 5.0f, 17.5f, 7.5f);
                c(canvas, 6.5f, 13.0f, 9.5f, 13.0f);
                c(canvas, 14.5f, 13.0f, 17.5f, 13.0f);
                c(canvas, 16.0f, 11.5f, 16.0f, 14.5f);
                break;
            case 20:
                RectF g13 = g(2.0f, 8.0f, 13.5f, 17.0f);
                float f16 = this.j;
                canvas.drawRoundRect(g13, 1.8f * f16, f16 * 1.8f, this.h);
                c(canvas, 15.0f, 11.0f, 15.0f, 14.0f);
                c(canvas, 5.0f, 12.5f, 10.5f, 12.5f);
                this.i.reset();
                Path path3 = this.i;
                RectF rectF = new RectF(l(18.0f), m(3.5f), l(21.0f), m(15.0f));
                float f17 = this.j;
                Path.Direction direction2 = Path.Direction.CW;
                path3.addRoundRect(rectF, 1.5f * f17, f17 * 1.5f, direction2);
                Path path4 = new Path();
                path4.addCircle(l(19.5f), m(17.8f), this.j * 2.8f, direction2);
                this.i.op(path4, Path.Op.UNION);
                canvas.drawPath(this.i, this.h);
                break;
            case 21:
                canvas.drawCircle(l(8.0f), m(17.0f), this.j * 2.6f, this.h);
                canvas.drawCircle(l(17.5f), m(15.0f), this.j * 2.6f, this.h);
                c(canvas, 10.6f, 17.0f, 10.6f, 5.5f);
                c(canvas, 20.1f, 15.0f, 20.1f, 3.5f);
                c(canvas, 10.6f, 5.5f, 20.1f, 3.5f);
                break;
            case 22:
                f(canvas, false, 6.5f, 7.5f, 17.0f, 16.5f, 12.0f, 21.0f, 12.0f, 3.0f, 17.0f, 7.5f, 6.5f, 16.5f);
                break;
            case 23:
                RectF g14 = g(3.0f, 3.0f, 21.0f, 21.0f);
                float f18 = this.j;
                canvas.drawRoundRect(g14, f18 * 5.0f, f18 * 5.0f, this.h);
                f(canvas, true, 10.0f, 8.5f, 16.0f, 12.0f, 10.0f, 15.5f);
                break;
            case 24:
                f(canvas, true, 12.0f, 3.0f, 20.0f, 20.5f, 12.0f, 16.0f, 4.0f, 20.5f);
                break;
            case 25:
                canvas.drawCircle(l(5.5f), m(18.5f), this.j * 2.0f, this.h);
                canvas.drawCircle(l(18.5f), m(5.5f), this.j * 2.0f, this.h);
                f(canvas, false, 7.5f, 18.5f, 15.0f, 18.5f, 15.0f, 12.0f, 9.0f, 12.0f, 9.0f, 5.5f, 16.5f, 5.5f);
                break;
            case 26:
                canvas.drawArc(g(3.0f, 4.0f, 21.0f, 22.0f), 150.0f, 240.0f, false, this.h);
                c(canvas, 12.0f, 13.0f, 16.5f, 8.5f);
                break;
            case 27:
                canvas.drawCircle(l(12.0f), m(4.5f), this.j * 2.0f, this.h);
                RectF g15 = g(6.0f, 8.0f, 18.0f, 21.0f);
                float f19 = this.j;
                canvas.drawRoundRect(g15, f19 * 3.0f, f19 * 3.0f, this.h);
                c(canvas, 7.5f, 9.5f, 16.5f, 19.5f);
                break;
            case 28:
                f(canvas, true, 12.0f, 3.5f, 21.5f, 20.0f, 2.5f, 20.0f);
                c(canvas, 12.0f, 9.0f, 12.0f, 13.5f);
                c(canvas, 12.0f, 16.5f, 12.0f, 16.6f);
                break;
            case 29:
                this.i.reset();
                this.i.moveTo(l(12.0f), m(3.0f));
                this.i.cubicTo(l(12.0f), m(3.0f), l(18.5f), m(10.0f), l(18.5f), m(14.5f));
                this.i.arcTo(g(5.5f, 8.0f, 18.5f, 21.0f), 0.0f, 180.0f);
                this.i.cubicTo(l(5.5f), m(10.0f), l(12.0f), m(3.0f), l(12.0f), m(3.0f));
                canvas.drawPath(this.i, this.h);
                break;
            case 30:
                this.i.reset();
                this.i.moveTo(l(2.5f), m(10.0f));
                this.i.quadTo(l(12.0f), m(3.5f), l(21.5f), m(10.0f));
                canvas.drawPath(this.i, this.h);
                this.i.reset();
                Path path5 = this.i;
                RectF rectF2 = new RectF(l(4.0f), m(12.0f), l(20.0f), m(15.5f));
                float f20 = this.j;
                path5.addRoundRect(rectF2, 1.75f * f20, f20 * 1.75f, Path.Direction.CW);
                canvas.drawPath(this.i, this.h);
                c(canvas, 7.0f, 18.5f, 6.2f, 20.5f);
                c(canvas, 12.0f, 18.5f, 12.0f, 20.8f);
                c(canvas, 17.0f, 18.5f, 17.8f, 20.5f);
                break;
            case 31:
                f(canvas, false, 3.5f, 21.0f, 3.5f, 11.0f, 9.0f, 11.0f);
                f(canvas, false, 9.0f, 21.0f, 9.0f, 4.0f, 15.5f, 4.0f, 15.5f, 21.0f);
                f(canvas, false, 15.5f, 13.0f, 20.5f, 13.0f, 20.5f, 21.0f);
                c(canvas, 2.0f, 21.0f, 22.0f, 21.0f);
                c(canvas, 11.5f, 8.0f, 13.0f, 8.0f);
                c(canvas, 11.5f, 12.0f, 13.0f, 12.0f);
                c(canvas, 11.5f, 16.0f, 13.0f, 16.0f);
                c(canvas, 5.5f, 15.0f, 7.0f, 15.0f);
                c(canvas, 17.5f, 17.0f, 18.5f, 17.0f);
                break;
            case 32:
                float[][] fArr = {new float[]{10.5f, 13.5f, 8.0f}, new float[]{18.5f, 5.5f, 3.2f}};
                for (int i3 = 0; i3 < 2; i3++) {
                    float[] fArr2 = fArr[i3];
                    float f21 = fArr2[0];
                    float f22 = fArr2[1];
                    float f23 = fArr2[2];
                    float f24 = 0.28f * f23;
                    this.i.reset();
                    float f25 = f22 - f23;
                    this.i.moveTo(l(f21), m(f25));
                    float f26 = f21 + f24;
                    float f27 = f22 - f24;
                    this.i.quadTo(l(f26), m(f27), l(f21 + f23), m(f22));
                    float f28 = f22 + f24;
                    this.i.quadTo(l(f26), m(f28), l(f21), m(f22 + f23));
                    float f29 = f21 - f24;
                    this.i.quadTo(l(f29), m(f28), l(f21 - f23), m(f22));
                    this.i.quadTo(l(f29), m(f27), l(f21), m(f25));
                    this.i.close();
                    canvas.drawPath(this.i, this.h);
                }
                break;
            case 33:
                for (int i4 = 0; i4 < 3; i4++) {
                    float f30 = (i4 * 6) + 6;
                    this.i.reset();
                    this.i.moveTo(l(f30 - 2.0f), m(4.0f));
                    this.i.cubicTo(l(f30 + 2.0f), m(8.0f), l(f30 - 3.0f), m(13.0f), l(f30 + 1.0f), m(20 - (i4 * 2)));
                    canvas.drawPath(this.i, this.h);
                }
                break;
            case 34:
                canvas.drawArc(g(6.5f, 10.5f, 17.5f, 21.5f), 180.0f, 180.0f, false, this.h);
                c(canvas, 2.5f, 16.0f, 21.5f, 16.0f);
                c(canvas, 12.0f, 4.0f, 12.0f, 7.5f);
                c(canvas, 5.5f, 7.5f, 7.5f, 9.5f);
                c(canvas, 18.5f, 7.5f, 16.5f, 9.5f);
                c(canvas, 6.5f, 20.0f, 17.5f, 20.0f);
                break;
            case 35:
                int i5 = 0;
                while (i5 < 2) {
                    float f31 = (i5 * 6) + 9;
                    this.i.reset();
                    this.i.moveTo(l(2.5f), m(f31));
                    float f32 = f31 - 3.0f;
                    this.i.quadTo(l(f2), m(f32), l(f), m(f31));
                    float f33 = f31 + 3.0f;
                    this.i.quadTo(l(10.0f), m(f33), l(12.5f), m(f31));
                    this.i.quadTo(l(15.0f), m(f32), l(17.5f), m(f31));
                    this.i.quadTo(l(20.0f), m(f33), l(21.5f), m(f31));
                    canvas.drawPath(this.i, this.h);
                    i5++;
                    f = 7.5f;
                    f2 = 5.0f;
                }
                break;
            case 36:
                f(canvas, true, 13.5f, 2.5f, 5.5f, 13.5f, 11.5f, 13.5f, 10.0f, 21.5f, 18.5f, 10.0f, 12.5f, 10.0f);
                break;
            case 37:
                f(canvas, true, 12.0f, 2.5f, 17.5f, 10.0f, 14.5f, 10.0f, 19.0f, 16.5f, 5.0f, 16.5f, 9.5f, 10.0f, 6.5f, 10.0f);
                c(canvas, 12.0f, 16.5f, 12.0f, 21.5f);
                break;
            case 38:
                RectF g16 = g(4.5f, 4.2f, 19.5f, 21.5f);
                float f34 = this.j;
                canvas.drawRoundRect(g16, 2.2f * f34, f34 * 2.2f, this.h);
                RectF g17 = g(9.0f, 2.4f, 15.0f, 5.6f);
                float f35 = this.j;
                canvas.drawRoundRect(g17, 1.0f * f35, f35 * 1.0f, this.h);
                c(canvas, 8.8f, 17.6f, 8.8f, 15.0f);
                c(canvas, 12.0f, 17.6f, 12.0f, 11.4f);
                c(canvas, 15.2f, 17.6f, 15.2f, 13.2f);
                break;
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:11:0x0a6e  */
    /* JADX WARN: Removed duplicated region for block: B:14:0x0a87  */
    /* JADX WARN: Removed duplicated region for block: B:17:0x0a92  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    boolean j(Canvas canvas) {
        Path path;
        Path path2;
        Path path3;
        Path path4;
        Path path5;
        Path path6;
        Path path7;
        Path path8;
        Path path9;
        Path path10;
        Path path11;
        Path path12;
        z2 z2Var = this;
        z2Var.m = canvas;
        Path a2 = z2Var.a();
        Path a3 = z2Var.a();
        Path a4 = z2Var.a();
        Path a5 = z2Var.a();
        float f = 9.0f;
        float f2 = 2.6f;
        switch (z2Var.b) {
            case 1:
                path = a2;
                path2 = a4;
                z2Var.e(path, 12.0f, 2.8f, 21.6f, 11.2f, 19.3f, 11.2f, 19.3f, 20.6f, 4.7f, 20.6f, 4.7f, 11.2f, 2.4f, 11.2f);
                path3 = a3;
                z2Var.h(path3, 10.0f, 14.0f, 14.0f, 20.8f, 1.0f);
                if (!path3.isEmpty()) {
                    path.op(path3, Path.Op.DIFFERENCE);
                }
                z2Var.d(z2Var.c, Paint.Style.FILL, z2Var.d);
                canvas.drawPath(path, z2Var.h);
                if (!path2.isEmpty()) {
                    canvas.drawPath(path2, z2Var.h);
                }
                if (!a5.isEmpty()) {
                    z2Var.k(a5);
                }
                return true;
            case 2:
                path = a2;
                path4 = a3;
                path2 = a4;
                path.moveTo(z2Var.l(2.4f), z2Var.m(16.4f));
                path.lineTo(z2Var.l(2.4f), z2Var.m(12.6f));
                path.quadTo(z2Var.l(2.4f), z2Var.m(11.0f), z2Var.l(4.0f), z2Var.m(10.6f));
                path.lineTo(z2Var.l(7.0f), z2Var.m(9.8f));
                path.lineTo(z2Var.l(9.4f), z2Var.m(6.3f));
                path.quadTo(z2Var.l(10.1f), z2Var.m(5.4f), z2Var.l(11.2f), z2Var.m(5.4f));
                path.lineTo(z2Var.l(16.0f), z2Var.m(5.4f));
                path.quadTo(z2Var.l(17.1f), z2Var.m(5.4f), z2Var.l(17.7f), z2Var.m(6.3f));
                path.lineTo(z2Var.l(20.1f), z2Var.m(9.8f));
                path.quadTo(z2Var.l(21.6f), z2Var.m(10.4f), z2Var.l(21.6f), z2Var.m(12.0f));
                path.lineTo(z2Var.l(21.6f), z2Var.m(16.4f));
                path.close();
                z2Var.e(path4, 10.3f, 9.6f, 11.7f, 7.2f, 15.4f, 7.2f, 17.4f, 9.6f);
                z2Var.b(path4, 7.0f, 16.6f, 3.1f);
                z2Var.b(path4, 17.0f, 16.6f, 3.1f);
                z2Var.b(path2, 7.0f, 16.6f, 2.2f);
                z2Var.b(path2, 17.0f, 16.6f, 2.2f);
                path3 = path4;
                if (!path3.isEmpty()) {
                }
                z2Var.d(z2Var.c, Paint.Style.FILL, z2Var.d);
                canvas.drawPath(path, z2Var.h);
                if (!path2.isEmpty()) {
                }
                if (!a5.isEmpty()) {
                }
                return true;
            case 3:
                path4 = a3;
                path2 = a4;
                z2Var.h(a2, 2.0f, 6.5f, 19.6f, 17.5f, 2.6f);
                z2Var = this;
                z2Var.h(a2, 19.9f, 9.8f, 22.3f, 14.2f, 1.0f);
                path = a2;
                z2Var.e(path4, 11.9f, 7.7f, 7.2f, 12.9f, 10.6f, 12.9f, 9.6f, 16.3f, 14.4f, 11.1f, 10.9f, 11.1f);
                path3 = path4;
                if (!path3.isEmpty()) {
                }
                z2Var.d(z2Var.c, Paint.Style.FILL, z2Var.d);
                canvas.drawPath(path, z2Var.h);
                if (!path2.isEmpty()) {
                }
                if (!a5.isEmpty()) {
                }
                return true;
            case 4:
            case 8:
            case 22:
            case 23:
            case 24:
            case 31:
            case 33:
            case 34:
            default:
                return false;
            case 5:
                path5 = a2;
                path4 = a3;
                path2 = a4;
                z2Var.b(path5, 11.0f, 13.0f, 8.6f);
                z2Var.b(path4, 15.8f, 8.8f, 7.2f);
                path = path5;
                path3 = path4;
                if (!path3.isEmpty()) {
                }
                z2Var.d(z2Var.c, Paint.Style.FILL, z2Var.d);
                canvas.drawPath(path, z2Var.h);
                if (!path2.isEmpty()) {
                }
                if (!a5.isEmpty()) {
                }
                return true;
            case 6:
                path5 = a2;
                path4 = a3;
                path2 = a4;
                z2Var.e(path5, 2.4f, 20.2f, 12.0f, 4.4f, 21.6f, 20.2f);
                z2Var.e(path4, 9.0f, 20.4f, 12.0f, 13.4f, 15.0f, 20.4f);
                a5.moveTo(z2Var.l(12.0f), z2Var.m(4.6f));
                a5.lineTo(z2Var.l(10.2f), z2Var.m(2.2f));
                a5.moveTo(z2Var.l(12.0f), z2Var.m(4.6f));
                a5.lineTo(z2Var.l(13.8f), z2Var.m(2.2f));
                path = path5;
                path3 = path4;
                if (!path3.isEmpty()) {
                }
                z2Var.d(z2Var.c, Paint.Style.FILL, z2Var.d);
                canvas.drawPath(path, z2Var.h);
                if (!path2.isEmpty()) {
                }
                if (!a5.isEmpty()) {
                }
                return true;
            case 7:
                path5 = a2;
                path4 = a3;
                z2Var.b(path5, 12.0f, 12.0f, 9.6f);
                z2Var.b(path4, 12.0f, 12.0f, 7.1f);
                z2Var.b(a4, 12.0f, 12.0f, 2.7f);
                z2Var.h(a4, 3.2f, 10.9f, 9.6f, 13.1f, 0.6f);
                z2Var = this;
                z2Var.h(a4, 14.4f, 10.9f, 20.8f, 13.1f, 0.6f);
                z2Var.h(a4, 10.9f, 14.4f, 13.1f, 20.8f, 0.6f);
                path2 = a4;
                path = path5;
                path3 = path4;
                if (!path3.isEmpty()) {
                }
                z2Var.d(z2Var.c, Paint.Style.FILL, z2Var.d);
                canvas.drawPath(path, z2Var.h);
                if (!path2.isEmpty()) {
                }
                if (!a5.isEmpty()) {
                }
                return true;
            case 9:
                path4 = a3;
                z2Var.b(a2, 12.0f, 12.0f, 7.2f);
                for (int i = 0; i < 8; i++) {
                    Path a6 = z2Var.a();
                    z2Var.h(a6, 10.4f, 1.6f, 13.6f, 6.2f, 0.9f);
                    Matrix matrix = new Matrix();
                    matrix.setRotate(i * 45, z2Var.l(12.0f), z2Var.m(12.0f));
                    a6.transform(matrix);
                    a2.op(a6, Path.Op.UNION);
                }
                z2Var.b(path4, 12.0f, 12.0f, 3.2f);
                path = a2;
                path2 = a4;
                path3 = path4;
                if (!path3.isEmpty()) {
                }
                z2Var.d(z2Var.c, Paint.Style.FILL, z2Var.d);
                canvas.drawPath(path, z2Var.h);
                if (!path2.isEmpty()) {
                }
                if (!a5.isEmpty()) {
                }
                return true;
            case 10:
            case 13:
                path5 = a2;
                path2 = a4;
                z2Var.h(path5, 2.0f, 6.5f, 19.6f, 17.5f, 2.6f);
                z2Var = this;
                z2Var.h(path5, 19.9f, 9.8f, 22.3f, 14.2f, 1.0f);
                z2Var.h(a3, 3.9f, 8.4f, 17.7f, 15.6f, 1.3f);
                path4 = a3;
                z2Var.h(path2, 5.3f, 9.8f, 13.6f, 14.2f, 0.8f);
                path = path5;
                path3 = path4;
                if (!path3.isEmpty()) {
                }
                z2Var.d(z2Var.c, Paint.Style.FILL, z2Var.d);
                canvas.drawPath(path, z2Var.h);
                if (!path2.isEmpty()) {
                }
                if (!a5.isEmpty()) {
                }
                return true;
            case 11:
                path6 = a2;
                path7 = a3;
                path2 = a4;
                for (int i2 = 0; i2 < 3; i2++) {
                    double d = i2;
                    Double.isNaN(d);
                    double d2 = (d * 1.0471975511965976d) + 1.5707963267948966d;
                    float cos = ((float) Math.cos(d2)) * 8.6f;
                    float sin = ((float) Math.sin(d2)) * 8.6f;
                    float f3 = 12.0f - cos;
                    float f4 = 12.0f - sin;
                    a5.moveTo(z2Var.l(f3), z2Var.m(f4));
                    float f5 = cos + 12.0f;
                    float f6 = sin + 12.0f;
                    a5.lineTo(z2Var.l(f5), z2Var.m(f6));
                    z2Var.b(path6, f3, f4, 1.6f);
                    z2Var.b(path6, f5, f6, 1.6f);
                }
                z2Var.b(path6, 12.0f, 12.0f, 2.6f);
                path = path6;
                path3 = path7;
                if (!path3.isEmpty()) {
                }
                z2Var.d(z2Var.c, Paint.Style.FILL, z2Var.d);
                canvas.drawPath(path, z2Var.h);
                if (!path2.isEmpty()) {
                }
                if (!a5.isEmpty()) {
                }
                return true;
            case 12:
                z2Var.h(a2, 3.0f, 10.4f, 21.0f, 18.2f, 2.6f);
                path6 = a2;
                z2Var.e(path6, 5.6f, 10.8f, 7.5f, 4.8f, 16.5f, 4.8f, 18.4f, 10.8f);
                z2Var.e(a3, 8.4f, 6.3f, 15.6f, 6.3f, 16.8f, 10.0f, 7.2f, 10.0f);
                z2Var.b(a3, 6.9f, 14.1f, 1.5f);
                z2Var.b(a3, 17.1f, 14.1f, 1.5f);
                z2Var.h(a3, 9.6f, 13.4f, 14.4f, 14.9f, 0.7f);
                path7 = a3;
                z2Var = this;
                path8 = a4;
                z2Var.h(path8, 4.2f, 17.6f, 7.8f, 21.2f, 1.0f);
                z2Var.h(path8, 16.2f, 17.6f, 19.8f, 21.2f, 1.0f);
                path2 = path8;
                path = path6;
                path3 = path7;
                if (!path3.isEmpty()) {
                }
                z2Var.d(z2Var.c, Paint.Style.FILL, z2Var.d);
                canvas.drawPath(path, z2Var.h);
                if (!path2.isEmpty()) {
                }
                if (!a5.isEmpty()) {
                }
                return true;
            case 14:
                z2Var.h(a2, 2.8f, 2.8f, 13.2f, 21.2f, 1.8f);
                z2Var = this;
                z2Var.h(a3, 5.1f, 5.1f, 10.9f, 18.9f, 0.6f);
                a5.moveTo(z2Var.l(9.4f), z2Var.m(12.0f));
                a5.lineTo(z2Var.l(21.0f), z2Var.m(12.0f));
                a5.moveTo(z2Var.l(17.4f), z2Var.m(8.4f));
                a5.lineTo(z2Var.l(21.0f), z2Var.m(12.0f));
                a5.lineTo(z2Var.l(17.4f), z2Var.m(15.6f));
                path2 = a4;
                path3 = a3;
                path = a2;
                if (!path3.isEmpty()) {
                }
                z2Var.d(z2Var.c, Paint.Style.FILL, z2Var.d);
                canvas.drawPath(path, z2Var.h);
                if (!path2.isEmpty()) {
                }
                if (!a5.isEmpty()) {
                }
                return true;
            case 15:
            case 16:
                path9 = a2;
                path7 = a3;
                path2 = a4;
                z2Var = this;
                z2Var.h(path9, 6.4f, 8.0f, 17.6f, 15.2f, 2.4f);
                z2Var.e(path9, 8.6f, 14.8f, 15.4f, 14.8f, 13.6f, 17.8f, 10.4f, 17.8f);
                z2Var.h(path9, 8.7f, 2.8f, 10.8f, 8.4f, 0.8f);
                z2Var.h(path9, 13.2f, 2.8f, 15.3f, 8.4f, 0.8f);
                a5.moveTo(z2Var.l(12.0f), z2Var.m(17.6f));
                a5.lineTo(z2Var.l(12.0f), z2Var.m(21.6f));
                path = path9;
                path3 = path7;
                if (!path3.isEmpty()) {
                }
                z2Var.d(z2Var.c, Paint.Style.FILL, z2Var.d);
                canvas.drawPath(path, z2Var.h);
                if (!path2.isEmpty()) {
                }
                if (!a5.isEmpty()) {
                }
                return true;
            case 17:
                path7 = a3;
                path2 = a4;
                path9 = a2;
                z2Var.h(path9, 3.5f, 4.6f, 20.5f, 7.4f, 1.4f);
                z2Var = this;
                z2Var.h(path9, 3.5f, 10.6f, 20.5f, 13.4f, 1.4f);
                z2Var.h(path9, 3.5f, 16.6f, 20.5f, 19.4f, 1.4f);
                path = path9;
                path3 = path7;
                if (!path3.isEmpty()) {
                }
                z2Var.d(z2Var.c, Paint.Style.FILL, z2Var.d);
                canvas.drawPath(path, z2Var.h);
                if (!path2.isEmpty()) {
                }
                if (!a5.isEmpty()) {
                }
                return true;
            case 18:
            case 26:
                path6 = a2;
                path2 = a4;
                z2Var.b(path6, 12.0f, 14.5f, 9.6f);
                z2Var.b(a3, 12.0f, 14.5f, 7.0f);
                z2Var.h(a3, 0.0f, 17.2f, 24.0f, 24.0f, 0.0f);
                path7 = a3;
                z2Var.b(path2, 12.0f, 14.5f, 2.3f);
                a5.moveTo(z2Var.l(12.0f), z2Var.m(14.5f));
                a5.lineTo(z2Var.l(16.6f), z2Var.m(8.6f));
                path = path6;
                path3 = path7;
                if (!path3.isEmpty()) {
                }
                z2Var.d(z2Var.c, Paint.Style.FILL, z2Var.d);
                canvas.drawPath(path, z2Var.h);
                if (!path2.isEmpty()) {
                }
                if (!a5.isEmpty()) {
                }
                return true;
            case 19:
                path2 = a4;
                z2Var.h(a2, 2.0f, 7.5f, 22.0f, 19.8f, 2.2f);
                z2Var = this;
                z2Var.h(a2, 5.0f, 4.6f, 9.0f, 8.0f, 0.7f);
                z2Var.h(a2, 15.0f, 4.6f, 19.0f, 8.0f, 0.7f);
                path3 = a3;
                z2Var.h(path3, 5.0f, 12.8f, 9.4f, 14.4f, 0.6f);
                z2Var.h(path3, 14.6f, 12.8f, 19.0f, 14.4f, 0.6f);
                z2Var.h(path3, 16.0f, 11.4f, 17.6f, 15.8f, 0.6f);
                path = a2;
                if (!path3.isEmpty()) {
                }
                z2Var.d(z2Var.c, Paint.Style.FILL, z2Var.d);
                canvas.drawPath(path, z2Var.h);
                if (!path2.isEmpty()) {
                }
                if (!a5.isEmpty()) {
                }
                return true;
            case 20:
                path10 = a2;
                path4 = a3;
                path2 = a4;
                z2Var.h(path10, 3.8f, 2.6f, 9.6f, 15.4f, 2.8f);
                z2Var = this;
                z2Var.h(path10, 3.8f, 12.4f, 14.8f, 17.8f, 2.6f);
                z2Var.h(path10, 5.4f, 17.0f, 7.6f, 21.4f, 0.8f);
                a5.moveTo(z2Var.l(17.4f), z2Var.m(3.4f));
                a5.quadTo(z2Var.l(19.6f), z2Var.m(6.2f), z2Var.l(17.4f), z2Var.m(9.0f));
                a5.quadTo(z2Var.l(15.2f), z2Var.m(11.8f), z2Var.l(17.4f), z2Var.m(14.6f));
                a5.moveTo(z2Var.l(21.2f), z2Var.m(3.4f));
                a5.quadTo(z2Var.l(23.2f), z2Var.m(6.2f), z2Var.l(21.2f), z2Var.m(9.0f));
                a5.quadTo(z2Var.l(19.2f), z2Var.m(11.8f), z2Var.l(21.2f), z2Var.m(14.6f));
                path = path10;
                path3 = path4;
                if (!path3.isEmpty()) {
                }
                z2Var.d(z2Var.c, Paint.Style.FILL, z2Var.d);
                canvas.drawPath(path, z2Var.h);
                if (!path2.isEmpty()) {
                }
                if (!a5.isEmpty()) {
                }
                return true;
            case 21:
                path10 = a2;
                path4 = a3;
                path2 = a4;
                z2Var.b(path10, 7.0f, 18.0f, 3.2f);
                z2Var.b(path10, 17.6f, 16.0f, 3.2f);
                z2Var.h(path10, 8.6f, 5.4f, 10.2f, 18.0f, 0.5f);
                z2Var = this;
                z2Var.h(path10, 19.2f, 3.4f, 20.8f, 16.0f, 0.5f);
                z2Var.e(path10, 8.6f, 5.4f, 20.8f, 2.9f, 20.8f, 6.4f, 8.6f, 8.9f);
                path = path10;
                path3 = path4;
                if (!path3.isEmpty()) {
                }
                z2Var.d(z2Var.c, Paint.Style.FILL, z2Var.d);
                canvas.drawPath(path, z2Var.h);
                if (!path2.isEmpty()) {
                }
                if (!a5.isEmpty()) {
                }
                return true;
            case 25:
                path10 = a2;
                path4 = a3;
                path2 = a4;
                z2Var.b(path10, 5.5f, 18.5f, 2.9f);
                z2Var.b(path10, 18.5f, 5.5f, 2.9f);
                z2Var.b(path4, 5.5f, 18.5f, 1.1f);
                z2Var.b(path4, 18.5f, 5.5f, 1.1f);
                a5.moveTo(z2Var.l(8.6f), z2Var.m(18.5f));
                a5.lineTo(z2Var.l(15.0f), z2Var.m(18.5f));
                a5.quadTo(z2Var.l(18.5f), z2Var.m(18.5f), z2Var.l(18.5f), z2Var.m(15.2f));
                a5.quadTo(z2Var.l(18.5f), z2Var.m(12.0f), z2Var.l(15.0f), z2Var.m(12.0f));
                a5.lineTo(z2Var.l(9.0f), z2Var.m(12.0f));
                a5.quadTo(z2Var.l(5.5f), z2Var.m(12.0f), z2Var.l(5.5f), z2Var.m(8.8f));
                a5.quadTo(z2Var.l(5.5f), z2Var.m(5.5f), z2Var.l(9.0f), z2Var.m(5.5f));
                a5.lineTo(z2Var.l(15.4f), z2Var.m(5.5f));
                path = path10;
                path3 = path4;
                if (!path3.isEmpty()) {
                }
                z2Var.d(z2Var.c, Paint.Style.FILL, z2Var.d);
                canvas.drawPath(path, z2Var.h);
                if (!path2.isEmpty()) {
                }
                if (!a5.isEmpty()) {
                }
                return true;
            case 27:
                path4 = a3;
                path2 = a4;
                z2Var.b(a2, 12.0f, 4.8f, 2.7f);
                path10 = a2;
                z2Var.h(path10, 6.4f, 8.6f, 17.6f, 21.6f, 3.6f);
                z2Var.e(path4, 6.2f, 12.6f, 7.9f, 10.9f, 17.8f, 19.8f, 16.1f, 21.5f);
                path = path10;
                path3 = path4;
                if (!path3.isEmpty()) {
                }
                z2Var.d(z2Var.c, Paint.Style.FILL, z2Var.d);
                canvas.drawPath(path, z2Var.h);
                if (!path2.isEmpty()) {
                }
                if (!a5.isEmpty()) {
                }
                return true;
            case 28:
                path2 = a4;
                a2.moveTo(z2Var.l(10.3f), z2Var.m(4.0f));
                a2.quadTo(z2Var.l(12.0f), z2Var.m(1.4f), z2Var.l(13.7f), z2Var.m(4.0f));
                a2.lineTo(z2Var.l(21.9f), z2Var.m(18.2f));
                a2.quadTo(z2Var.l(23.2f), z2Var.m(20.8f), z2Var.l(20.2f), z2Var.m(20.8f));
                a2.lineTo(z2Var.l(3.8f), z2Var.m(20.8f));
                a2.quadTo(z2Var.l(0.8f), z2Var.m(20.8f), z2Var.l(2.1f), z2Var.m(18.2f));
                a2.close();
                z2Var.h(a3, 11.0f, 8.4f, 13.0f, 14.8f, 1.0f);
                path4 = a3;
                z2Var.b(path4, 12.0f, 17.4f, 1.3f);
                path = a2;
                path3 = path4;
                if (!path3.isEmpty()) {
                }
                z2Var.d(z2Var.c, Paint.Style.FILL, z2Var.d);
                canvas.drawPath(path, z2Var.h);
                if (!path2.isEmpty()) {
                }
                if (!a5.isEmpty()) {
                }
                return true;
            case 29:
                path7 = a3;
                path2 = a4;
                a2.moveTo(z2Var.l(12.0f), z2Var.m(2.6f));
                a2.cubicTo(z2Var.l(15.6f), z2Var.m(7.4f), z2Var.l(19.2f), z2Var.m(11.2f), z2Var.l(19.2f), z2Var.m(14.8f));
                a2.cubicTo(z2Var.l(19.2f), z2Var.m(18.8f), z2Var.l(16.0f), z2Var.m(21.6f), z2Var.l(12.0f), z2Var.m(21.6f));
                a2.cubicTo(z2Var.l(8.0f), z2Var.m(21.6f), z2Var.l(4.8f), z2Var.m(18.8f), z2Var.l(4.8f), z2Var.m(14.8f));
                a2.cubicTo(z2Var.l(4.8f), z2Var.m(11.2f), z2Var.l(8.4f), z2Var.m(7.4f), z2Var.l(12.0f), z2Var.m(2.6f));
                a2.close();
                path = a2;
                path3 = path7;
                if (!path3.isEmpty()) {
                }
                z2Var.d(z2Var.c, Paint.Style.FILL, z2Var.d);
                canvas.drawPath(path, z2Var.h);
                if (!path2.isEmpty()) {
                }
                if (!a5.isEmpty()) {
                }
                return true;
            case 30:
                path7 = a3;
                path2 = a4;
                a2.moveTo(z2Var.l(3.8f), z2Var.m(13.4f));
                a2.cubicTo(z2Var.l(3.8f), z2Var.m(5.6f), z2Var.l(20.2f), z2Var.m(5.6f), z2Var.l(20.2f), z2Var.m(13.4f));
                path9 = a2;
                path9.close();
                z2Var.h(path9, 2.8f, 12.8f, 21.2f, 15.2f, 1.1f);
                a5.moveTo(z2Var.l(8.0f), z2Var.m(17.8f));
                a5.lineTo(z2Var.l(7.0f), z2Var.m(20.8f));
                a5.moveTo(z2Var.l(12.0f), z2Var.m(17.8f));
                a5.lineTo(z2Var.l(12.0f), z2Var.m(21.2f));
                a5.moveTo(z2Var.l(16.0f), z2Var.m(17.8f));
                a5.lineTo(z2Var.l(17.0f), z2Var.m(20.8f));
                path = path9;
                path3 = path7;
                if (!path3.isEmpty()) {
                }
                z2Var.d(z2Var.c, Paint.Style.FILL, z2Var.d);
                canvas.drawPath(path, z2Var.h);
                if (!path2.isEmpty()) {
                }
                if (!a5.isEmpty()) {
                }
                return true;
            case 32:
                path11 = a2;
                path7 = a3;
                path12 = a4;
                z2Var.e(path11, 11.0f, 3.0f, 13.0f, 10.0f, 20.0f, 12.0f, 13.0f, 14.0f, 11.0f, 21.0f, 9.0f, 14.0f, 2.0f, 12.0f, 9.0f, 10.0f);
                z2Var.e(path11, 19.0f, 1.8f, 19.7f, 4.3f, 22.2f, 5.0f, 19.7f, 5.7f, 19.0f, 8.2f, 18.3f, 5.7f, 15.8f, 5.0f, 18.3f, 4.3f);
                path = path11;
                path2 = path12;
                path3 = path7;
                if (!path3.isEmpty()) {
                }
                z2Var.d(z2Var.c, Paint.Style.FILL, z2Var.d);
                canvas.drawPath(path, z2Var.h);
                if (!path2.isEmpty()) {
                }
                if (!a5.isEmpty()) {
                }
                return true;
            case 35:
                path11 = a2;
                path7 = a3;
                path12 = a4;
                float[] fArr = {6.5f, 12.0f, 17.5f};
                int i3 = 0;
                while (i3 < 3) {
                    float f7 = fArr[i3];
                    a5.moveTo(z2Var.l(3.0f), z2Var.m(f7));
                    float f8 = f7 - f2;
                    a5.quadTo(z2Var.l(6.0f), z2Var.m(f8), z2Var.l(f), z2Var.m(f7));
                    a5.quadTo(z2Var.l(12.0f), z2Var.m(f7 + 2.6f), z2Var.l(15.0f), z2Var.m(f7));
                    a5.quadTo(z2Var.l(18.0f), z2Var.m(f8), z2Var.l(21.0f), z2Var.m(f7));
                    i3++;
                    f2 = 2.6f;
                    f = 9.0f;
                }
                path = path11;
                path2 = path12;
                path3 = path7;
                if (!path3.isEmpty()) {
                }
                z2Var.d(z2Var.c, Paint.Style.FILL, z2Var.d);
                canvas.drawPath(path, z2Var.h);
                if (!path2.isEmpty()) {
                }
                if (!a5.isEmpty()) {
                }
                return true;
            case 36:
                path11 = a2;
                path7 = a3;
                path12 = a4;
                z2Var.e(path11, 13.5f, 2.5f, 5.5f, 13.5f, 11.5f, 13.5f, 10.0f, 21.5f, 18.5f, 10.0f, 12.5f, 10.0f);
                path = path11;
                path2 = path12;
                path3 = path7;
                if (!path3.isEmpty()) {
                }
                z2Var.d(z2Var.c, Paint.Style.FILL, z2Var.d);
                canvas.drawPath(path, z2Var.h);
                if (!path2.isEmpty()) {
                }
                if (!a5.isEmpty()) {
                }
                return true;
            case 37:
                path7 = a3;
                path12 = a4;
                z2Var.e(a2, 12.0f, 2.0f, 18.2f, 9.8f, 5.8f, 9.8f);
                z2Var.e(a2, 12.0f, 5.8f, 19.8f, 15.4f, 4.2f, 15.4f);
                z2Var.h(a2, 10.8f, 14.6f, 13.2f, 21.4f, 0.6f);
                path = a2;
                path2 = path12;
                path3 = path7;
                if (!path3.isEmpty()) {
                }
                z2Var.d(z2Var.c, Paint.Style.FILL, z2Var.d);
                canvas.drawPath(path, z2Var.h);
                if (!path2.isEmpty()) {
                }
                if (!a5.isEmpty()) {
                }
                return true;
            case 38:
                z2Var.h(a2, 4.2f, 3.8f, 19.8f, 21.8f, 2.6f);
                path6 = a2;
                z2Var = this;
                z2Var.h(a3, 6.5f, 6.4f, 17.5f, 19.5f, 1.2f);
                path7 = a3;
                path8 = a4;
                z2Var.h(path8, 8.4f, 2.0f, 15.6f, 6.2f, 1.3f);
                z2Var.h(path8, 8.2f, 14.6f, 10.2f, 17.6f, 0.6f);
                z2Var.h(path8, 11.0f, 10.8f, 13.0f, 17.6f, 0.6f);
                z2Var.h(path8, 13.8f, 12.8f, 15.8f, 17.6f, 0.6f);
                path2 = path8;
                path = path6;
                path3 = path7;
                if (!path3.isEmpty()) {
                }
                z2Var.d(z2Var.c, Paint.Style.FILL, z2Var.d);
                canvas.drawPath(path, z2Var.h);
                if (!path2.isEmpty()) {
                }
                if (!a5.isEmpty()) {
                }
                return true;
        }
    }

    void k(Path path) {
        d(this.c, Paint.Style.STROKE, this.j * 2.2f);
        this.m.drawPath(path, this.h);
    }

    float l(float f) {
        return this.k + (f * this.j);
    }

    float m(float f) {
        return this.l + (f * this.j);
    }

    @Override // android.graphics.drawable.Drawable
    public void setAlpha(int i) {
        this.g = i;
        invalidateSelf();
    }

    @Override // android.graphics.drawable.Drawable
    public void setColorFilter(ColorFilter colorFilter) {
        this.h.setColorFilter(colorFilter);
    }
}
