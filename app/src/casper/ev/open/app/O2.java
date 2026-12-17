package casper.ev.open.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/* loaded from: classes.dex */
final class O2 extends View {

    /* renamed from: a, reason: collision with root package name */
    boolean f58a;
    boolean b;
    final Paint c;
    final RectF mRect = new RectF();
    Runnable d;
    final /* synthetic */ VehicleActivity e;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    O2(VehicleActivity vehicleActivity) {
        super(vehicleActivity);
        this.e = vehicleActivity;
        this.c = new Paint(1);
        setClickable(true);
        setOnClickListener(new N2(this, vehicleActivity));
    }

    void a(boolean z, boolean z2) {
        if (z == this.f58a && z2 == this.b) {
            return;
        }
        this.f58a = z;
        this.b = z2;
        if (isShown()) {
            invalidate();
        }
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        float width = getWidth();
        float height = getHeight();
        float f = height / 2.0f;
        Paint paint = this.c;
        Paint.Style style = Paint.Style.FILL;
        paint.setStyle(style);
        this.c.setColor((this.f58a && this.b) ? VehicleActivity.m7 : VehicleActivity.s7);
        this.mRect.set(0.0f, 0.0f, width, height);
        canvas.drawRoundRect(this.mRect, f, f, this.c);
        if (!this.f58a || !this.b) {
            this.c.setStyle(Paint.Style.STROKE);
            this.c.setStrokeWidth(this.e.n0(1.0f));
            this.c.setColor(VehicleActivity.i7);
            this.mRect.set(0.5f, 0.5f, width - 0.5f, height - 0.5f);
            canvas.drawRoundRect(this.mRect, f, f, this.c);
        }
        this.c.setStyle(style);
        this.c.setColor(this.b ? -1 : VehicleActivity.h7);
        canvas.drawCircle(this.f58a ? width - f : f, f, f - this.e.n0(4.0f), this.c);
    }
}
