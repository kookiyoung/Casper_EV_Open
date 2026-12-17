package casper.ev.open.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.view.View;
import java.io.InputStream;

/* renamed from: casper.ev.open.app.q2, reason: case insensitive filesystem */
/* loaded from: classes.dex */
final class C0067q2 extends View {

    /* renamed from: a, reason: collision with root package name */
    final Paint f162a;
    final Paint b;
    String c;
    int d;
    Bitmap e;

    C0067q2(Context context) {
        super(context);
        this.f162a = new Paint(1);
        this.b = new Paint(3);
        this.c = "12V";
        this.d = -1;
        try {
            InputStream open = context.getAssets().open("rocket_logo.png");
            this.e = BitmapFactory.decodeStream(open);
            open.close();
        } catch (Throwable unused) {
            this.e = null;
        }
    }

    void a(String str, int i) {
        if (str.equals(this.c) && i == this.d) {
            return;
        }
        this.c = str;
        this.d = i;
        invalidate();
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        float width = getWidth();
        float height = getHeight();
        float min = Math.min(0.9f * width, 1.2f * height);
        float f = min * 0.7f;
        float f2 = (width - min) / 2.0f;
        float f3 = ((height - f) / 2.0f) + (0.06f * f);
        float f4 = f * 0.2f;
        float f5 = min * 0.035f;
        this.f162a.setStyle(Paint.Style.FILL);
        this.f162a.setShader(null);
        this.f162a.setColor(1711276032);
        canvas.drawOval(new RectF((0.04f * min) + f2, (0.93f * f) + f3, (0.96f * min) + f2, (1.07f * f) + f3), this.f162a);
        float f6 = min * 0.11f;
        float f7 = 0.13f * f;
        float f8 = f3 - (f7 * 0.8f);
        float[] fArr = {f2 + f6, (0.79f * min) + f2};
        int[] iArr = {-13668394, -2608070};
        int[] iArr2 = {-14791526, -6545371};
        int i = 0;
        for (int i2 = 2; i < i2; i2 = 2) {
            this.f162a.setColor(-15394788);
            float f9 = fArr[i];
            float f10 = f6 * 0.15f;
            float f11 = f7;
            int[] iArr3 = iArr;
            int[] iArr4 = iArr2;
            float f12 = 0.4f * f5;
            canvas.drawRoundRect(new RectF(f9 - f10, f8 + (0.55f * f11), f9 + (1.15f * f6), f3 + 2.0f), f12, f12, this.f162a);
            float f13 = f8 + f11;
            this.f162a.setShader(new LinearGradient(0.0f, f8, 0.0f, f13, iArr3[i], iArr4[i], Shader.TileMode.CLAMP));
            float f14 = fArr[i];
            RectF rectF = new RectF(f14, f8, f14 + f6, f13);
            float f15 = f6 * 0.22f;
            canvas.drawRoundRect(rectF, f15, f15, this.f162a);
            this.f162a.setShader(null);
            this.f162a.setColor(1442840575);
            float f16 = fArr[i];
            float f17 = f6 * 0.1f;
            canvas.drawRoundRect(new RectF(f16 + f10, (f11 * 0.1f) + f8, f16 + (0.85f * f6), f8 + (0.28f * f11)), f17, f17, this.f162a);
            i++;
            f7 = f11;
            iArr = iArr3;
            iArr2 = iArr4;
        }
        RectF rectF2 = new RectF(f2, (f4 * 0.6f) + f3, f2 + min, f3 + f);
        Paint paint = this.f162a;
        float f18 = rectF2.top;
        float f19 = rectF2.bottom;
        Shader.TileMode tileMode = Shader.TileMode.CLAMP;
        paint.setShader(new LinearGradient(0.0f, f18, 0.0f, f19, -13222842, -14736599, tileMode));
        canvas.drawRoundRect(rectF2, f5, f5, this.f162a);
        this.f162a.setShader(null);
        RectF rectF3 = new RectF(f2 - (0.012f * min), f3, (1.012f * min) + f2, f3 + f4);
        this.f162a.setShader(new LinearGradient(0.0f, rectF3.top, 0.0f, rectF3.bottom, -11906724, -13617859, tileMode));
        canvas.drawRoundRect(rectF3, f5, f5, this.f162a);
        this.f162a.setShader(null);
        this.f162a.setColor(587202559);
        float f20 = rectF3.left + f5;
        float f21 = rectF3.top;
        canvas.drawRect(f20, f21 + 1.0f, rectF3.right - f5, f21 + Math.max(2.0f, f * 0.008f), this.f162a);
        this.f162a.setTextAlign(Paint.Align.CENTER);
        this.f162a.setTypeface(Typeface.DEFAULT_BOLD);
        this.f162a.setTextSize(0.62f * f4);
        this.f162a.setColor(-8411416);
        float f22 = f6 / 2.0f;
        float f23 = 0.22f * f4;
        canvas.drawText("−", fArr[0] + f22, rectF3.centerY() + f23, this.f162a);
        this.f162a.setColor(-1013107);
        canvas.drawText("+", fArr[1] + f22, rectF3.centerY() + f23, this.f162a);
        this.f162a.setColor(-15592425);
        float f24 = rectF2.top + (f4 * 0.75f);
        float max = Math.max(2.0f, 0.018f * f);
        float f25 = 0.17f * min;
        for (int i3 = 0; i3 < 4; i3++) {
            float f26 = (min * 0.07f) + f2 + ((i3 * ((0.86f * min) - f25)) / 3.0f);
            canvas.drawRoundRect(new RectF(f26, f24, f26 + f25, f24 + max), max, max, this.f162a);
        }
        RectF rectF4 = new RectF((min * 0.08f) + f2, f24 + (0.07f * f), f2 + (0.92f * min), rectF2.bottom - (0.1f * f));
        this.f162a.setShader(new LinearGradient(rectF4.left, rectF4.top, rectF4.right, rectF4.bottom, -14989705, -16049615, Shader.TileMode.CLAMP));
        float f27 = f5 * 0.6f;
        canvas.drawRoundRect(rectF4, f27, f27, this.f162a);
        this.f162a.setShader(null);
        this.f162a.setStyle(Paint.Style.STROKE);
        this.f162a.setStrokeWidth(Math.max(1.0f, f * 0.006f));
        this.f162a.setColor(1430026432);
        canvas.drawRoundRect(rectF4, f27, f27, this.f162a);
        this.f162a.setStyle(Paint.Style.FILL);
        float width2 = rectF4.left + (rectF4.width() * 0.08f);
        if (this.e != null) {
            float width3 = rectF4.width() * 0.5f;
            canvas.drawBitmap(this.e, (Rect) null, new RectF(width2, rectF4.top + (rectF4.height() * 0.15f), width3 + width2, rectF4.top + (rectF4.height() * 0.15f) + ((this.e.getHeight() * width3) / this.e.getWidth())), this.b);
        }
        float height2 = rectF4.top + (rectF4.height() * 0.8f);
        float width4 = rectF4.right - (rectF4.width() * 0.08f);
        this.f162a.setTypeface(Typeface.DEFAULT_BOLD);
        this.f162a.setTextAlign(Paint.Align.RIGHT);
        this.f162a.setTextSize(rectF4.height() * 0.24f);
        this.f162a.setColor(-2694414);
        if (this.c.equals("12V")) {
            canvas.drawText("12V", width4, height2, this.f162a);
            return;
        }
        this.f162a.setTextAlign(Paint.Align.LEFT);
        this.f162a.setTextSize(rectF4.height() * 0.3f);
        this.f162a.setColor(this.d);
        canvas.drawText(this.c, width2, height2, this.f162a);
    }
}
