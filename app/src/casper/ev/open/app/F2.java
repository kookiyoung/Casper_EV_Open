package casper.ev.open.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.View;

/* loaded from: classes.dex */
final class F2 extends View {

    /* renamed from: a, reason: collision with root package name */
    final int f25a;
    final boolean b;
    final String c;
    int d;
    int e;
    final Paint f;
    final Path g;
    float h;
    float i;
    float j;
    final /* synthetic */ VehicleActivity k;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    F2(VehicleActivity vehicleActivity, Context context, int i, boolean z, String str) {
        super(context);
        this.k = vehicleActivity;
        this.d = -1;
        this.e = -34243;
        this.f = new Paint(1);
        this.g = new Path();
        this.f25a = i;
        this.b = z;
        this.c = str;
        setContentDescription(str);
    }

    float a(float f) {
        float f2 = this.i;
        if (this.b) {
            f = 24.0f - f;
        }
        return f2 + (f * this.h);
    }

    float b(float f) {
        return this.j + (f * this.h);
    }

    void c(float f, float f2, float f3, float f4) {
        this.g.quadTo(a(f), b(f2), a(f3), b(f4));
    }

    void d(int i, int i2) {
        if (i == this.d && i2 == this.e) {
            return;
        }
        this.d = i;
        this.e = i2;
        invalidate();
    }

    /* JADX WARN: Removed duplicated region for block: B:40:0x0217  */
    /* JADX WARN: Removed duplicated region for block: B:43:0x021d  */
    /* JADX WARN: Removed duplicated region for block: B:64:0x028f  */
    /* JADX WARN: Removed duplicated region for block: B:71:0x034a  */
    /* JADX WARN: Removed duplicated region for block: B:84:0x0219  */
    @Override // android.view.View
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    protected void onDraw(Canvas canvas) {
        int i;
        int i2;
        String sb;
        float f;
        int i3;
        float min;
        float n0;
        int n02;
        int i4 = 0;
        int i5;
        float width = getWidth();
        float height = getHeight();
        float n03 = this.k.n0(1.0f);
        boolean z = this.d > 0;
        float max = Math.max(this.k.n0(3.0f), Math.min(this.k.n0(12.0f), this.k.n0(M0.j) / 2.0f));
        RectF rectF = new RectF(n03, n03, width - n03, height - n03);
        Paint paint = this.f;
        Paint.Style style = Paint.Style.FILL;
        paint.setStyle(style);
        Paint paint2 = this.f;
        if (z) {
            i = this.e & 16777215;
            i2 = 855638016;
        } else {
            i = VehicleActivity.f7 & 16777215;
            i2 = 251658240;
        }
        paint2.setColor(i | i2);
        canvas.drawRoundRect(rectF, max, max, this.f);
        this.f.setStyle(Paint.Style.STROKE);
        this.f.setStrokeWidth(n03);
        this.f.setColor(z ? this.e : (VehicleActivity.f7 & 16777215) | 603979776);
        canvas.drawRoundRect(rectF, max, max, this.f);
        int i6 = z ? this.e : VehicleActivity.g7;
        this.f.setStyle(style);
        this.f.setTextSize(getResources().getDisplayMetrics().scaledDensity * 12.0f);
        this.f.setTextAlign(Paint.Align.CENTER);
        this.f.setTypeface(z ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        this.f.setColor(z ? VehicleActivity.f7 : VehicleActivity.g7);
        if (this.f25a == 3) {
            StringBuilder sb2 = new StringBuilder();
            sb2.append(this.c);
            sb2.append(this.d == 1 ? " 켜짐" : "");
            sb = sb2.toString();
        } else {
            StringBuilder sb3 = new StringBuilder();
            sb3.append(this.c);
            sb3.append(z ? " " + this.d + "단" : "");
            sb = sb3.toString();
        }
        Paint.FontMetrics fontMetrics = this.f.getFontMetrics();
        float f2 = fontMetrics.descent - fontMetrics.ascent;
        boolean z2 = this.f25a == 3;
        if (z2) {
            f = 2.0f;
            i3 = 16777215;
            min = Math.min(height - this.k.n0(10.0f), this.k.n0(40.0f));
        } else {
            f = 2.0f;
            i3 = 16777215;
            min = Math.min((height - f2) - this.k.n0(14.0f), Math.min(0.42f * width, this.k.n0(52.0f)));
        }
        this.h = min / 24.0f;
        if (z2) {
            canvas.drawText(sb, width / f, (height / f) - ((fontMetrics.ascent + fontMetrics.descent) / f), this.f);
            this.i = this.k.n0(16.0f);
            this.j = (height - min) / f;
        } else {
            canvas.drawText(sb, width / f, (height - this.k.n0(8.0f)) - fontMetrics.descent, this.f);
            float n04 = this.k.n0(8.0f);
            this.j = n04 + (((((height - f2) - this.k.n0(12.0f)) - n04) - min) / f);
            this.i = this.b ? this.k.n0(14.0f) : (width - this.k.n0(14.0f)) - min;
        }
        float n05 = this.k.n0(18.0f);
        float n06 = this.k.n0(4.0f);
        if (z2) {
            n02 = this.k.n0(16.0f);
        } else {
            if (!this.b) {
                n0 = this.k.n0(14.0f);
                i4 = z2 ? 1 : 2;
                i5 = 0;
                while (i5 < i4) {
                    int i7 = (!z2 && i5 == 0) ? 2 : 1;
                    float f3 = z2 ? (height / f) - (n06 / f) : this.j + ((i5 == 0 ? 0.34f : 0.62f) * min);
                    this.f.setColor(this.d >= i7 ? this.e : (VehicleActivity.f7 & i3) | 805306368);
                    float f4 = n06 / f;
                    canvas.drawRoundRect(new RectF(n0, f3, n0 + n05, f3 + n06), f4, f4, this.f);
                    i5++;
                }
                this.f.setColor(i6);
                Paint paint3 = this.f;
                Paint.Style style2 = Paint.Style.STROKE;
                paint3.setStyle(style2);
                this.f.setStrokeWidth(this.h * 1.5f);
                this.f.setStrokeCap(Paint.Cap.ROUND);
                this.f.setStrokeJoin(Paint.Join.ROUND);
                if (this.f25a == 3) {
                    float f5 = this.i;
                    float f6 = this.h;
                    canvas.drawCircle(f5 + (f6 * 12.0f), this.j + (15.0f * f6), f6 * 7.5f, this.f);
                    float f7 = this.i;
                    float f8 = this.h;
                    float f9 = this.j;
                    canvas.drawLine((4.8f * f8) + f7, (f8 * 15.5f) + f9, f7 + (19.2f * f8), f9 + (f8 * 15.5f), this.f);
                    float f10 = this.i;
                    float f11 = this.h;
                    float f12 = this.j;
                    canvas.drawLine((f11 * 12.0f) + f10, (15.5f * f11) + f12, f10 + (12.0f * f11), f12 + (f11 * 22.3f), this.f);
                    for (int i8 = 0; i8 < 3; i8++) {
                        float f13 = (i8 * 3.4f) + 8.6f;
                        this.g.reset();
                        Path path = this.g;
                        float f14 = this.i;
                        float f15 = this.h;
                        path.moveTo(f14 + (f13 * f15), this.j + (f15 * 6.0f));
                        Path path2 = this.g;
                        float f16 = this.i;
                        float f17 = this.h;
                        float f18 = this.j;
                        path2.quadTo(((f13 - 0.9f) * f17) + f16, (4.5f * f17) + f18, f16 + (f13 * f17), f18 + (f17 * 3.0f));
                        Path path3 = this.g;
                        float f19 = this.i;
                        float f20 = this.h;
                        float f21 = this.j;
                        path3.quadTo(((f13 + 0.9f) * f20) + f19, (f20 * 1.5f) + f21, f19 + (f13 * f20), f21);
                        canvas.drawPath(this.g, this.f);
                    }
                    return;
                }
                this.g.reset();
                this.g.moveTo(a(15.5f), b(18.5f));
                this.g.lineTo(a(19.5f), b(6.5f));
                c(20.5f, 4.2f, 21.6f, 6.6f);
                this.g.lineTo(a(18.2f), b(19.6f));
                canvas.drawPath(this.g, this.f);
                this.g.reset();
                this.g.moveTo(a(7.0f), b(18.5f));
                this.g.lineTo(a(17.5f), b(18.5f));
                this.g.lineTo(a(16.5f), b(21.5f));
                this.g.lineTo(a(8.5f), b(21.5f));
                this.g.close();
                canvas.drawPath(this.g, this.f);
                this.f.setStyle(Paint.Style.FILL);
                canvas.drawCircle(a(20.3f), b(2.6f), this.h * 1.3f, this.f);
                this.f.setStyle(style2);
                if (this.f25a == 1) {
                    for (int i9 = 0; i9 < 3; i9++) {
                        float f22 = (i9 * 2.6f) + 7.6f;
                        this.g.reset();
                        this.g.moveTo(a(f22), b(16.2f));
                        c(f22 - 0.9f, 14.6f, f22, 13.0f);
                        c(f22 + 0.9f, 11.4f, f22, 9.8f);
                        canvas.drawPath(this.g, this.f);
                        this.g.reset();
                        this.g.moveTo(a(f22 - 1.1f), b(11.0f));
                        this.g.lineTo(a(f22), b(9.6f));
                        this.g.lineTo(a(f22 + 1.1f), b(11.0f));
                        canvas.drawPath(this.g, this.f);
                    }
                    return;
                }
                this.f.setStrokeWidth(this.h * 1.2f);
                for (int i10 = 0; i10 < 4; i10++) {
                    double radians = Math.toRadians((i10 * 90) + 20);
                    float cos = (((float) Math.cos(radians)) * 4.2f) + 10.5f;
                    float sin = (((float) Math.sin(radians)) * 4.2f) + 12.5f;
                    this.g.reset();
                    this.g.moveTo(a(10.5f), b(12.5f));
                    double d = radians - 0.7d;
                    c((((float) Math.cos(d)) * 4.6f) + 10.5f, (((float) Math.sin(d)) * 4.6f) + 12.5f, cos, sin);
                    double d2 = 0.9d + radians;
                    double d3 = radians + 1.3d;
                    c((((float) Math.cos(d2)) * 4.4f) + 10.5f, (((float) Math.sin(d2)) * 4.4f) + 12.5f, 10.5f + (((float) Math.cos(d3)) * 0.8f), 12.5f + (((float) Math.sin(d3)) * 0.8f));
                    canvas.drawPath(this.g, this.f);
                }
                return;
            }
            n02 = this.k.n0(14.0f);
        }
        n0 = (width - n02) - n05;
        if (!z2) {
        }
        i5 = 0;
        while (i5 < i4) {
            break;
        }
        this.f.setColor(i6);
        Paint paint32 = this.f;
        Paint.Style style22 = Paint.Style.STROKE;
        paint32.setStyle(style22);
        this.f.setStrokeWidth(this.h * 1.5f);
        this.f.setStrokeCap(Paint.Cap.ROUND);
        this.f.setStrokeJoin(Paint.Join.ROUND);
        if (this.f25a != 3) {
        }
    }
}
