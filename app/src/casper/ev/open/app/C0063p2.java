package casper.ev.open.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/* renamed from: casper.ev.open.app.p2, reason: case insensitive filesystem */
/* loaded from: classes.dex */
final class C0063p2 extends View {

    /* renamed from: a, reason: collision with root package name */
    final Paint f158a;
    final RectF mRect = new RectF();
    final int b;
    int c;
    float d;
    float e;

    C0063p2(Context context, int i) {
        super(context);
        this.f158a = new Paint(1);
        this.e = -1.0f;
        this.b = i;
    }

    void a(float f) {
        float clamped = Math.max(0.0f, Math.min(1.0f, f));
        if (Math.abs(clamped - this.d) < 0.002f) {
            return;
        }
        this.d = clamped;
        if (isShown()) {
            invalidate();
        }
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        float height = getHeight();
        float f = height / 2.0f;
        Paint paint = this.f158a;
        int i = this.c;
        if (i == 0) {
            i = VehicleActivity.F7;
        }
        paint.setColor(i);
        this.mRect.set(0.0f, 0.0f, getWidth(), height);
        canvas.drawRoundRect(this.mRect, f, f, this.f158a);
        this.f158a.setColor(this.b);
        if (this.d > 0.0f) {
            this.mRect.set(0.0f, 0.0f, Math.max(height, getWidth() * this.d), height);
            canvas.drawRoundRect(this.mRect, f, f, this.f158a);
        }
        if (this.e >= 0.0f) {
            this.f158a.setColor(VehicleActivity.n7);
            float width = getWidth() * this.e;
            float f2 = height / 4.0f;
            canvas.drawRect(width - f2, 0.0f, width + f2, height, this.f158a);
        }
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        setMeasuredDimension(View.MeasureSpec.getSize(i), VehicleActivity.E7);
    }
}
