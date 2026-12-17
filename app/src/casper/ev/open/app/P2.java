package casper.ev.open.app;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

/* loaded from: classes.dex */
class P2 extends Drawable {

    /* renamed from: a, reason: collision with root package name */
    final Paint f62a;
    final float b;
    final float c;
    final boolean d;

    P2(int i, float f, float f2) {
        this(i, f, f2, false);
    }

    @Override // android.graphics.drawable.Drawable
    public void draw(Canvas canvas) {
        android.graphics.Rect r0 = getBounds();
        float exactCenterX = r0.exactCenterX();
        float f = this.d ? r0.top + (this.b * 2.0f) : r0.bottom - (this.b * 2.5f);
        float f2 = this.c;
        RectF rectF = new RectF(exactCenterX - (f2 / 2.0f), f, exactCenterX + (f2 / 2.0f), this.b + f);
        float f3 = this.b;
        canvas.drawRoundRect(rectF, f3 / 2.0f, f3 / 2.0f, this.f62a);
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

    P2(int i, float f, float f2, boolean z) {
        Paint paint = new Paint(1);
        this.f62a = paint;
        paint.setColor(i);
        this.b = f;
        this.c = f2;
        this.d = z;
    }
}
