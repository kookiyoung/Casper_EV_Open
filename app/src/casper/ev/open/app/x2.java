package casper.ev.open.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/* loaded from: classes.dex */
final class x2 extends View {

    /* renamed from: a, reason: collision with root package name */
    final Paint f190a;
    final RectF mRect = new RectF();
    int b;
    int c;
    int d;

    x2(Context context) {
        super(context);
        this.f190a = new Paint(1);
        this.b = 0;
    }

    void a(int i) {
        if (i == this.b) {
            return;
        }
        this.b = i;
        if (isShown()) {
            invalidate();
        }
    }

    int b(float f) {
        float height = ((getHeight() - getPaddingTop()) - getPaddingBottom()) * 0.35f;
        return Math.max(1, Math.min(8, ((int) (f / (((getWidth() - (7.0f * height)) / 8.0f) + height))) + 1));
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        float paddingTop = getPaddingTop();
        float height = (getHeight() - paddingTop) - getPaddingBottom();
        float f = 0.35f * height;
        float width = (getWidth() - (f * 7.0f)) / 8.0f;
        int i = 0;
        while (i < 8) {
            this.f190a.setColor(i < this.b ? this.c : this.d);
            float f2 = i;
            float f3 = (((0.55f * f2) / 7.0f) + 0.45f) * height;
            float f4 = f2 * (width + f);
            float f5 = paddingTop + height;
            this.mRect.set(f4, f5 - f3, f4 + width, f5);
            float f6 = 0.3f * width;
            canvas.drawRoundRect(this.mRect, f6, f6, this.f190a);
            i++;
        }
    }
}
