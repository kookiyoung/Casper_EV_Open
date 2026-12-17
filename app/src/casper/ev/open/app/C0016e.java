package casper.ev.open.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/* renamed from: casper.ev.open.app.e, reason: case insensitive filesystem */
/* loaded from: classes.dex */
final class C0016e extends View {

    /* renamed from: a, reason: collision with root package name */
    final Paint f112a;
    final RectF mRect = new RectF();
    boolean b;

    C0016e(Context context) {
        super(context);
        this.f112a = new Paint(1);
    }

    void a(boolean z) {
        if (z == this.b) {
            return;
        }
        this.b = z;
        if (isShown()) {
            invalidate();
        }
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        float width = getWidth();
        float height = getHeight();
        float f = height / 2.0f;
        this.f112a.setColor(this.b ? AbstractC0020f.e : AbstractC0020f.n);
        this.mRect.set(0.0f, 0.0f, width, height);
        canvas.drawRoundRect(this.mRect, f, f, this.f112a);
        this.f112a.setColor(-1);
        canvas.drawCircle(this.b ? width - f : f, f, 0.74f * f, this.f112a);
    }
}
