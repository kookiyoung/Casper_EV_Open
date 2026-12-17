package casper.ev.open.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

/* loaded from: classes.dex */
final class K0 extends View {

    /* renamed from: a, reason: collision with root package name */
    final Paint f43a;
    final Path b;

    K0(Context context, int i) {
        super(context);
        Paint paint = new Paint(1);
        this.f43a = paint;
        this.b = new Path();
        paint.setColor(i);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStrokeCap(Paint.Cap.ROUND);
        setClickable(false);
        setFocusable(false);
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        float f = getResources().getDisplayMetrics().density;
        float width = getWidth() / 2.0f;
        float height = getHeight() / 2.0f;
        float f2 = (22.0f * f) / 2.0f;
        float f3 = width - f2;
        float f4 = width + f2;
        float f5 = (15.0f * f) / 2.0f;
        float f6 = height - f5;
        float f7 = height + f5;
        float f8 = f5 + f3;
        this.f43a.setStrokeWidth(1.6f * f);
        this.b.reset();
        this.b.moveTo(f3, height);
        this.b.lineTo(f8, f6);
        this.b.lineTo(f4, f6);
        this.b.lineTo(f4, f7);
        this.b.lineTo(f8, f7);
        this.b.close();
        canvas.drawPath(this.b, this.f43a);
        float f9 = ((f8 + f4) / 2.0f) + (0.5f * f);
        float f10 = f * 3.2f;
        float f11 = f9 - f10;
        float f12 = height - f10;
        float f13 = f9 + f10;
        float f14 = height + f10;
        canvas.drawLine(f11, f12, f13, f14, this.f43a);
        canvas.drawLine(f11, f14, f13, f12, this.f43a);
    }
}
