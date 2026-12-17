package casper.ev.open.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

/* loaded from: classes.dex */
final class B2 extends View {

    /* renamed from: a, reason: collision with root package name */
    final int f8a;
    boolean b;
    final Paint c;
    final Path d;
    int e;

    B2(Context context, int i) {
        super(context);
        this.c = new Paint(1);
        this.d = new Path();
        this.f8a = i;
        setClickable(true);
    }

    void a(boolean z) {
        if (z != this.b) {
            this.b = z;
            invalidate();
        }
    }

    @Override // android.view.View
    protected void drawableStateChanged() {
        super.drawableStateChanged();
        invalidate();
    }

    /* JADX WARN: Removed duplicated region for block: B:19:0x0124  */
    /* JADX WARN: Removed duplicated region for block: B:21:0x0150  */
    @Override // android.view.View
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    protected void onDraw(Canvas canvas) {
        float f;
        int i;
        float width = getWidth();
        float height = getHeight();
        float f2 = width / 2.0f;
        float f3 = height / 2.0f;
        float min = Math.min(width, height) / 2.0f;
        boolean z = this.f8a == 1;
        Paint paint = this.c;
        Paint.Style style = Paint.Style.FILL;
        paint.setStyle(style);
        float f4 = min * 0.42f;
        int i2 = this.e;
        if (i2 == 1) {
            this.c.setStyle(Paint.Style.STROKE);
            this.c.setStrokeWidth(0.06f * min);
            this.c.setColor(isPressed() ? -1 : -1711276033);
            canvas.drawCircle(f2, f3, 0.94f * min, this.c);
            this.c.setStyle(style);
            this.c.setColor(-1);
            f = 0.36f;
        } else {
            if (i2 != 2) {
                if (i2 == 3) {
                    this.c.setColor(isPressed() ? -5195580 : -1);
                } else {
                    this.c.setColor(isPressed() ? -12958896 : z ? VehicleActivity.f7 : VehicleActivity.s7);
                    canvas.drawCircle(f2, f3, min, this.c);
                    this.c.setColor(z ? VehicleActivity.d7 : VehicleActivity.f7);
                }
                this.d.reset();
                i = this.f8a;
                if (i != 1 && this.b) {
                    float f5 = f4 * 0.42f;
                    float f6 = f4 * 0.75f;
                    float f7 = f2 - f6;
                    float f8 = f3 - f4;
                    float f9 = f3 + f4;
                    canvas.drawRect(f7, f8, f7 + f5, f9, this.c);
                    float f10 = f2 + f6;
                    canvas.drawRect(f10 - f5, f8, f10, f9, this.c);
                    return;
                }
                if (i != 1) {
                    float f11 = f2 - (0.6f * f4);
                    this.d.moveTo(f11, f3 - f4);
                    this.d.lineTo(f2 + (0.95f * f4), f3);
                    this.d.lineTo(f11, f3 + f4);
                    this.d.close();
                    canvas.drawPath(this.d, this.c);
                    return;
                }
                float f12 = i == 2 ? 1.0f : -1.0f;
                float f13 = f12 * f4;
                float f14 = f2 - (0.8f * f13);
                float f15 = 0.85f * f4;
                float f16 = f3 - f15;
                this.d.moveTo(f14, f16);
                this.d.lineTo((0.45f * f13) + f2, f3);
                float f17 = f3 + f15;
                this.d.lineTo(f14, f17);
                this.d.close();
                canvas.drawPath(this.d, this.c);
                float f18 = f2 + (f13 * 0.5f);
                float f19 = (f12 * f4 * 0.28f) + f18;
                canvas.drawRect(Math.min(f18, f19), f16, Math.max(f18, f19), f17, this.c);
                return;
            }
            if (z) {
                this.c.setColor(-14933712);
                canvas.drawCircle(f2, f3, min, this.c);
                this.c.setStyle(Paint.Style.STROKE);
                this.c.setStrokeWidth(0.1f * min);
                this.c.setColor(-1756627);
                canvas.drawCircle(f2, f3, 0.88f * min, this.c);
                this.c.setStyle(style);
            }
            this.c.setColor(isPressed() ? -5195580 : -1);
            f = z ? 0.34f : 0.4f;
        }
        f4 = min * f;
        this.d.reset();
        i = this.f8a;
        if (i != 1) {
        }
        if (i != 1) {
        }
    }
}
