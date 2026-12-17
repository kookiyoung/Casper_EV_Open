package casper.ev.open.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

/* loaded from: classes.dex */
final class I2 extends View {

    /* renamed from: a, reason: collision with root package name */
    final Paint f37a;
    float[] b;

    I2(Context context) {
        super(context);
        this.f37a = new Paint(1);
    }

    void a(float[] fArr) {
        this.b = fArr;
        invalidate();
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        float width = getWidth();
        float height = getHeight();
        float f = height / 2.0f;
        this.f37a.setColor(VehicleActivity.F7);
        canvas.drawRoundRect(new RectF(0.0f, 0.0f, width, height), f, f, this.f37a);
        float[] fArr = this.b;
        if (fArr == null) {
            return;
        }
        float f2 = 0.0f;
        for (float f3 : fArr) {
            f2 += Math.max(0.0f, f3);
        }
        if (f2 <= 0.0f) {
            return;
        }
        canvas.save();
        Path path = new Path();
        path.addRoundRect(new RectF(0.0f, 0.0f, width, height), f, f, Path.Direction.CW);
        canvas.clipPath(path);
        int i = 0;
        float f4 = 0.0f;
        while (true) {
            float[] fArr2 = this.b;
            if (i >= fArr2.length) {
                canvas.restore();
                return;
            }
            float max = (Math.max(0.0f, fArr2[i]) / f2) * width;
            this.f37a.setColor(VehicleActivity.D7[Math.min(i, VehicleActivity.D7.length - 1)]);
            float f5 = f4 + max;
            canvas.drawRect(f4, 0.0f, f5, height, this.f37a);
            i++;
            f4 = f5;
        }
    }
}
