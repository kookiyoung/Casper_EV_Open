package casper.ev.open.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

/* renamed from: casper.ev.open.app.c, reason: case insensitive filesystem */
/* loaded from: classes.dex */
final class C0008c extends View {

    /* renamed from: a, reason: collision with root package name */
    final Paint f104a;
    final int b;
    boolean c;

    C0008c(Context context, int i) {
        super(context);
        this.f104a = new Paint(1);
        this.b = i;
    }

    void a(boolean z) {
        this.c = z;
        invalidate();
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        float width = getWidth();
        float height = getHeight();
        float min = Math.min(width, height) * 0.42f;
        float f = width / 2.0f;
        float f2 = height / 2.0f;
        this.f104a.setColor(this.c ? -1 : AbstractC0020f.m);
        int i = this.b;
        if (i == 0) {
            Path path = new Path();
            Path path2 = new Path();
            Path.Direction direction = Path.Direction.CW;
            path.addCircle(f, f2, min, direction);
            path2.addCircle(f + (0.55f * min), f2 - (0.45f * min), min * 0.85f, direction);
            path.op(path2, Path.Op.DIFFERENCE);
            this.f104a.setStyle(Paint.Style.FILL);
            canvas.drawPath(path, this.f104a);
            return;
        }
        if (i == 1) {
            this.f104a.setStyle(Paint.Style.STROKE);
            this.f104a.setStrokeWidth(0.18f * min);
            this.f104a.setStrokeCap(Paint.Cap.ROUND);
            canvas.drawArc(new RectF(f - min, f2 - min, f + min, f2 + min), 150.0f, 240.0f, false, this.f104a);
            canvas.drawLine(f, f2, f - (0.55f * min), f2 + (min * 0.45f), this.f104a);
            return;
        }
        this.f104a.setStyle(Paint.Style.STROKE);
        this.f104a.setStrokeWidth(0.14f * min);
        this.f104a.setStrokeCap(Paint.Cap.ROUND);
        float f3 = 0.2f * min;
        canvas.drawRoundRect(new RectF(f - min, f2 - (0.68f * min), f + min, f2 + (0.55f * min)), f3, f3, this.f104a);
        float f4 = 0.42f * min;
        float f5 = f2 + (min * 0.92f);
        canvas.drawLine(f - f4, f5, f + f4, f5, this.f104a);
    }
}
