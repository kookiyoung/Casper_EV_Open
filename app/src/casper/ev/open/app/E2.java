package casper.ev.open.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/* loaded from: classes.dex */
final class E2 extends View {

    /* renamed from: a, reason: collision with root package name */
    final Paint f21a;
    boolean b;
    boolean c;

    E2(Context context) {
        super(context);
        this.f21a = new Paint(1);
        this.c = true;
    }

    void a(boolean z, boolean z2) {
        this.b = z;
        this.c = z2;
        setAlpha(z2 ? 1.0f : 0.35f);
        setClickable(z2);
        invalidate();
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        float width = getWidth();
        float height = getHeight();
        float f = height / 2.0f;
        this.f21a.setColor(this.b ? VehicleActivity.l7 : -12959931);
        canvas.drawRoundRect(new RectF(0.0f, 0.0f, width, height), f, f, this.f21a);
        this.f21a.setColor(-1);
        canvas.drawCircle(this.b ? width - f : f, f, f - (height * 0.12f), this.f21a);
    }
}
