package casper.ev.open.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;
import java.io.InputStream;

/* loaded from: classes.dex */
final class R2 extends View {

    /* renamed from: a, reason: collision with root package name */
    final Paint f69a;
    final Paint b;
    final Path c;
    Bitmap d;
    Bitmap e;
    float f;
    float g;
    float h;
    float i;
    float j;
    final float[] k;
    final float[] l;
    final int m;

    R2(Context context) {
        super(context);
        Paint paint = new Paint(1);
        this.f69a = paint;
        this.b = new Paint(3);
        this.c = new Path();
        float[] fArr = new float[49];
        this.k = fArr;
        this.l = new float[fArr.length];
        this.j = context.getResources().getDisplayMetrics().density;
        paint.setStrokeCap(Paint.Cap.ROUND);
        try {
            InputStream open = context.getAssets().open("steering_wheel.png");
            this.d = BitmapFactory.decodeStream(open);
            open.close();
        } catch (Throwable unused) {
            this.d = null;
        }
        for (int i = 0; i < this.k.length; i++) {
            double radians = Math.toRadians((i * 5) - 210);
            this.k[i] = (float) Math.cos(radians);
            this.l[i] = (float) Math.sin(radians);
        }
        String str = M0.c;
        this.m = (str.equals("ccnc") || str.startsWith("lux_") || str.startsWith("fun_")) ? VehicleActivity.m7 : str.equals("id7") ? -14915116 : str.equals("rivian") ? -2055654 : str.equals("cc2") ? -6503169 : -30116;
        this.b.setColorFilter(b(str));
    }

    static ColorFilter b(String str) {
        float f;
        float f2;
        float f3;
        float f4;
        ColorMatrix colorMatrix = new ColorMatrix();
        float f5 = 1.12f;
        if (str.equals("ccnc")) {
            f = 0.25f;
            f2 = 0.86f;
            f4 = 1.02f;
            f3 = 4.0f;
        } else if (str.equals("id7")) {
            f2 = 0.95f;
            f4 = 0.97f;
            f = 0.0f;
            f5 = 1.0f;
            f3 = 0.0f;
        } else if (str.equals("rivian")) {
            f = 0.4f;
            f2 = 1.08f;
            f4 = 1.04f;
            f3 = 10.0f;
            f5 = 1.0f;
        } else {
            if (!str.equals("cc2")) {
                return null;
            }
            f = 0.15f;
            f2 = 0.94f;
            f3 = 12.0f;
            f4 = 1.0f;
        }
        colorMatrix.setSaturation(f);
        colorMatrix.postConcat(new ColorMatrix(new float[]{f2, 0.0f, 0.0f, 0.0f, f3, 0.0f, f4, 0.0f, 0.0f, f3, 0.0f, 0.0f, f5, 0.0f, f3, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f}));
        return new ColorMatrixColorFilter(colorMatrix);
    }

    void a(float f) {
        if (Math.abs(f - this.f) >= 0.5f) {
            this.f = f;
            if (isShown()) {
                invalidate();
            }
        }
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        if (this.i <= 0.0f) {
            return;
        }
        float max = Math.max(-120.0f, Math.min(120.0f, this.f));
        float f = this.i;
        float f2 = f * 1.04f;
        float f3 = f * 1.1f;
        float f4 = f * 1.16f;
        this.f69a.setStyle(Paint.Style.STROKE);
        int i = 0;
        while (true) {
            if (i >= this.k.length) {
                break;
            }
            int i2 = (i * 5) - 120;
            boolean z = true;
            boolean z2 = i2 % 30 == 0;
            if (max < 0.0f ? i2 > 0 || i2 < max : i2 < 0 || i2 > max) {
                z = false;
            }
            this.f69a.setStrokeWidth((z2 ? 1.6f : 1.0f) * this.j);
            this.f69a.setColor(z ? this.m : z2 ? VehicleActivity.g7 : (VehicleActivity.h7 & 16777215) | (-1946157056));
            float f5 = z2 ? f4 : f3;
            float f6 = this.g;
            float f7 = this.k[i];
            float f8 = this.h;
            float f9 = this.l[i];
            canvas.drawLine((f2 * f7) + f6, (f2 * f9) + f8, f6 + (f7 * f5), f8 + (f5 * f9), this.f69a);
            i++;
        }
        if (this.e != null) {
            canvas.save();
            canvas.rotate(this.f, this.g, this.h);
            canvas.drawBitmap(this.e, this.g - (this.e.getWidth() / 2.0f), this.h - (this.e.getHeight() / 2.0f), this.b);
            canvas.restore();
        }
        float f10 = this.h - f4;
        float f11 = this.j;
        float f12 = f10 - (1.0f * f11);
        float f13 = 4.5f * f11;
        this.c.reset();
        this.c.moveTo(this.g, (f11 * 6.0f) + f12);
        this.c.lineTo(this.g - f13, f12);
        this.c.lineTo(this.g + f13, f12);
        this.c.close();
        this.f69a.setStyle(Paint.Style.FILL);
        this.f69a.setColor(this.m);
        canvas.drawPath(this.c, this.f69a);
    }

    @Override // android.view.View
    protected void onSizeChanged(int i, int i2, int i3, int i4) {
        float f = this.j;
        float f2 = i;
        float f3 = i2;
        float min = Math.min(80.0f * f, Math.min(f2 / 2.36f, (f3 - (f * 2.0f)) / 2.2f));
        this.i = min;
        this.g = f2 / 2.0f;
        this.h = f3 - min;
        this.e = null;
        if (this.d == null || min <= 0.0f) {
            return;
        }
        int max = Math.max(1, Math.round(min * 2.0f * 0.98f));
        this.e = Bitmap.createScaledBitmap(this.d, max, max, true);
    }
}
