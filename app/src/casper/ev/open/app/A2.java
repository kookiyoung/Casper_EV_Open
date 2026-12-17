package casper.ev.open.app;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

/* loaded from: classes.dex */
final class A2 extends Drawable {

    /* renamed from: a, reason: collision with root package name */
    final Paint f3a = new Paint(1);
    final boolean b;
    final int c;
    final int d;
    final float e;
    final float f;
    final float g;
    final float h;

    A2(boolean z, int i, int i2, float f, float f2, float f3, float f4) {
        this.b = z;
        this.c = i;
        this.d = i2;
        this.e = f;
        this.f = f2;
        this.g = f3;
        this.h = f4;
    }

    @Override // android.graphics.drawable.Drawable
    public void draw(Canvas canvas) {
        int i;
        int i2;
        Rect bounds = getBounds();
        float f = bounds.left;
        float f2 = this.f;
        RectF rectF = new RectF(f + f2, bounds.top + f2, bounds.right - f2, bounds.bottom - f2);
        Paint paint = this.f3a;
        Paint.Style style = Paint.Style.FILL;
        paint.setStyle(style);
        Paint paint2 = this.f3a;
        if (this.b) {
            i = this.c & 16777215;
            i2 = 855638016;
        } else {
            i = this.d;
            i2 = 251658240;
        }
        paint2.setColor(i | i2);
        float f3 = this.e;
        canvas.drawRoundRect(rectF, f3, f3, this.f3a);
        this.f3a.setStyle(Paint.Style.STROKE);
        this.f3a.setStrokeWidth(this.f);
        this.f3a.setColor(this.b ? this.c : this.d | 603979776);
        float f4 = this.e;
        canvas.drawRoundRect(rectF, f4, f4, this.f3a);
        if (this.b) {
            this.f3a.setStyle(style);
            this.f3a.setColor(this.c);
            float exactCenterX = bounds.exactCenterX();
            float f5 = this.h;
            int i3 = bounds.top;
            float f6 = this.f;
            RectF rectF2 = new RectF(exactCenterX - (f5 / 2.0f), i3 + (f6 * 4.0f), exactCenterX + (f5 / 2.0f), i3 + (f6 * 4.0f) + this.g);
            float f7 = this.g;
            canvas.drawRoundRect(rectF2, f7 / 2.0f, f7 / 2.0f, this.f3a);
        }
    }

    @Override // android.graphics.drawable.Drawable
    public int getOpacity() {
        return -3;
    }

    @Override // android.graphics.drawable.Drawable
    public void setAlpha(int i) {
    }

    @Override // android.graphics.drawable.Drawable
    public void setColorFilter(ColorFilter colorFilter) {
    }
}
