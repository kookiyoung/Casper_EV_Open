package casper.ev.open.app;

import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.RectF;

/* loaded from: classes.dex */
class Y0 extends P2 {
    final /* synthetic */ VehicleActivity e;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    Y0(VehicleActivity vehicleActivity, int i, float f, float f2, boolean z) {
        super(i, f, f2, z);
        this.e = vehicleActivity;
    }

    @Override // casper.ev.open.app.P2, android.graphics.drawable.Drawable
    public void draw(Canvas canvas) {
        Rect bounds = getBounds();
        float exactCenterX = bounds.exactCenterX();
        float exactCenterY = bounds.exactCenterY();
        float f = this.c;
        float f2 = this.b;
        RectF rectF = new RectF(exactCenterX - (f / 2.0f), exactCenterY - (f2 / 2.0f), exactCenterX + (f / 2.0f), exactCenterY + (f2 / 2.0f));
        float f3 = this.b;
        canvas.drawRoundRect(rectF, f3 / 2.0f, f3 / 2.0f, this.f62a);
    }
}
