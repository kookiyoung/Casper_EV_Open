package casper.ev.open.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

/* loaded from: classes.dex */
final class v2 extends View {

    /* renamed from: a, reason: collision with root package name */
    final Paint f182a;
    final RectF mRect = new RectF();
    final Path mPath = new Path();
    final int[] b;
    float[] c;

    v2(Context context) {
        super(context);
        this.f182a = new Paint(1);
        this.b = new int[]{-12747777, -13319256, -7547814, -871619, -1019846};
    }

    void a(String str) {
        float[] fArr = null;
        try {
            String[] split = str.replaceAll("[\\[\\] ]", "").split(",");
            int length = split.length;
            float[] fArr2 = new float[length];
            float f = 0.0f;
            for (int i = 0; i < split.length; i++) {
                float max = Math.max(0.0f, Float.parseFloat(split[i]));
                fArr2[i] = max;
                f += max;
            }
            if (f > 0.0f) {
                for (int i2 = 0; i2 < length; i2++) {
                    fArr2[i2] = fArr2[i2] / f;
                }
                fArr = fArr2;
            }
        } catch (Throwable unused) {
        }
        this.c = fArr;
        if (isShown()) {
            invalidate();
        }
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        float width = getWidth();
        float height = getHeight();
        float f = height / 2.0f;
        this.f182a.setColor(VehicleActivity.F7);
        float f2 = 0.0f;
        this.mRect.set(0.0f, 0.0f, width, height);
        canvas.drawRoundRect(this.mRect, f, f, this.f182a);
        if (this.c == null) {
            return;
        }
        canvas.save();
        this.mPath.reset();
        this.mPath.addRoundRect(this.mRect, f, f, Path.Direction.CW);
        canvas.clipPath(this.mPath);
        int i = 0;
        while (i < this.c.length) {
            this.f182a.setColor(this.b[Math.min(i, this.b.length - 1)]);
            Canvas canvas2 = canvas;
            canvas2.drawRect(f2, 0.0f, f2 + (this.c[i] * width), height, this.f182a);
            f2 += this.c[i] * width;
            i++;
            canvas = canvas2;
        }
        canvas.restore();
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        setMeasuredDimension(View.MeasureSpec.getSize(i), VehicleActivity.E7);
    }
}
