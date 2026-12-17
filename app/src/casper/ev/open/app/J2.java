package casper.ev.open.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

/* loaded from: classes.dex */
final class J2 extends View {
    static final int[] c = {-11886849, -19129, -6642514};

    /* renamed from: a, reason: collision with root package name */
    final Paint f41a;
    float[] b;

    J2(Context context) {
        super(context);
        this.f41a = new Paint(1);
        this.b = new float[]{0.0f, 0.0f, 0.0f};
    }

    void a(float f, float f2, float f3) {
        this.b = new float[]{f, f2, f3};
        invalidate();
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        Canvas canvas2;
        float width = getWidth();
        float height = getHeight();
        float f = height / 2.0f;
        this.f41a.setColor(VehicleActivity.F7);
        canvas.drawRoundRect(new RectF(0.0f, 0.0f, width, height), f, f, this.f41a);
        float[] fArr = this.b;
        float f2 = fArr[0] + fArr[1] + fArr[2];
        if (f2 <= 0.0f) {
            return;
        }
        canvas.save();
        Path path = new Path();
        path.addRoundRect(new RectF(0.0f, 0.0f, width, height), f, f, Path.Direction.CW);
        canvas.clipPath(path);
        int i = 0;
        float f3 = 0.0f;
        while (i < 3) {
            float f4 = this.b[i];
            if (f4 <= 0.0f) {
                canvas2 = canvas;
            } else {
                this.f41a.setColor(c[i]);
                float f5 = f3 + ((f4 * width) / f2);
                canvas2 = canvas;
                canvas2.drawRect(f3, 0.0f, Math.max(f3, f5 - 0.0f), height, this.f41a);
                f3 = f5;
            }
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
