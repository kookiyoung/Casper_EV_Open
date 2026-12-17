package casper.ev.open.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.View;

/* loaded from: classes.dex */
final class y2 extends View {

    /* renamed from: a, reason: collision with root package name */
    final Paint f194a;
    final RectF mRect = new RectF();
    int b;

    y2(Context context) {
        super(context);
        this.f194a = new Paint(1);
        this.b = -1;
    }

    void a(int i) {
        if (i != this.b) {
            this.b = i;
            if (isShown()) {
                invalidate();
            }
        }
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        float width = getWidth();
        float height = getHeight();
        float min = Math.min(0.4f * width, 0.55f * height);
        float f = width / 2.0f;
        float f2 = (height * 0.5f) + (0.38f * min);
        this.mRect.set(f - min, f2 - min, f + min, f2 + min);
        RectF rectF = this.mRect;
        this.f194a.setStyle(Paint.Style.STROKE);
        this.f194a.setStrokeWidth(0.12f * min);
        this.f194a.setStrokeCap(Paint.Cap.ROUND);
        this.f194a.setColor(VehicleActivity.i7);
        canvas.drawArc(rectF, 180.0f, 180.0f, false, this.f194a);
        if (this.b > 0) {
            this.f194a.setColor(VehicleActivity.m7);
            canvas.drawArc(rectF, 180.0f, Math.min(this.b / 160.0f, 1.0f) * 180.0f, false, this.f194a);
        }
        this.f194a.setStyle(Paint.Style.FILL);
        this.f194a.setTextAlign(Paint.Align.CENTER);
        this.f194a.setColor(VehicleActivity.f7);
        this.f194a.setTextSize(0.58f * min);
        this.f194a.setTypeface(Typeface.DEFAULT_BOLD);
        int i = this.b;
        canvas.drawText(i >= 0 ? String.valueOf(i) : "—", f, f2 - (0.06f * min), this.f194a);
        this.f194a.setColor(VehicleActivity.g7);
        this.f194a.setTextSize(0.17f * min);
        this.f194a.setTypeface(Typeface.DEFAULT);
        canvas.drawText("km/h", f, f2 + (min * 0.2f), this.f194a);
    }
}
