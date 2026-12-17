package casper.ev.open.app;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

/* loaded from: classes.dex */
final class K2 extends Drawable {

    /* renamed from: a, reason: collision with root package name */
    final Paint f45a = new Paint();
    final int b;
    final int c;
    final float d;
    final boolean e;

    K2(int i, int i2, float f, boolean z) {
        this.b = i;
        this.c = i2;
        this.d = f;
        this.e = z;
    }

    @Override // android.graphics.drawable.Drawable
    public void draw(Canvas canvas) {
        Rect bounds = getBounds();
        this.f45a.setColor(this.c);
        canvas.drawRect(bounds, this.f45a);
        this.f45a.setColor(this.b);
        if (!this.e) {
            int i = bounds.left;
            canvas.drawRect(i, bounds.top, i + this.d, bounds.bottom, this.f45a);
        } else {
            float f = bounds.left;
            int i2 = bounds.top;
            canvas.drawRect(f, i2, bounds.right, i2 + this.d, this.f45a);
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
