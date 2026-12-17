package casper.ev.open.app;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

/* renamed from: casper.ev.open.app.r2, reason: case insensitive filesystem */
/* loaded from: classes.dex */
final class C0070r2 extends Drawable {

    /* renamed from: a, reason: collision with root package name */
    final int[] f166a;
    final int b;
    final int c;
    final int d;
    final Paint e = new Paint(1);

    C0070r2(int[] iArr, int i, int i2, int i3) {
        this.f166a = (int[]) iArr.clone();
        this.b = i;
        this.c = i2;
        this.d = i3;
    }

    int a(int i) {
        float f = i / 2.25f;
        return Math.round((f * 3.0f) + (0.25f * f * 2.0f));
    }

    @Override // android.graphics.drawable.Drawable
    public void draw(Canvas canvas) {
        Rect bounds = getBounds();
        float height = bounds.height() / 2.25f;
        float f = 0.25f * height;
        float f2 = 0.22f * height;
        float max = Math.max(1.0f, 0.14f * height);
        int i = 0;
        while (i < 5) {
            int i2 = i < 2 ? i == 0 ? 0 : 2 : i - 2;
            float f3 = height + f;
            float f4 = bounds.left + (i2 * f3);
            float f5 = bounds.top + ((i < 2 ? 0 : 1) * f3);
            float f6 = max / 2.0f;
            RectF rectF = new RectF(f4 + f6, f5 + f6, (f4 + height) - f6, (f5 + height) - f6);
            int i3 = this.f166a[i];
            if (i3 == 1 || i3 == 3) {
                this.e.setStyle(Paint.Style.FILL);
                this.e.setColor(i3 == 1 ? this.b : this.d);
            } else {
                this.e.setStyle(Paint.Style.STROKE);
                this.e.setStrokeWidth(max);
                this.e.setColor(i3 == 2 ? this.c : (this.c & 16777215) | 1426063360);
            }
            canvas.drawRoundRect(rectF, f2, f2, this.e);
            i++;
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
