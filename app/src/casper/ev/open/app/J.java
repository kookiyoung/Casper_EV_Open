package casper.ev.open.app;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

/* loaded from: classes.dex */
class J extends Drawable {

    /* renamed from: a, reason: collision with root package name */
    final Paint f38a = new Paint(1);
    final /* synthetic */ boolean b;
    final /* synthetic */ StatusActivity c;

    J(StatusActivity statusActivity, boolean z) {
        this.c = statusActivity;
        this.b = z;
    }

    @Override // android.graphics.drawable.Drawable
    public void draw(Canvas canvas) {
        Rect bounds = getBounds();
        float height = bounds.height();
        float width = bounds.width();
        this.f38a.setColor(this.b ? StatusActivity.R0 : StatusActivity.P0);
        float f = height / 2.0f;
        canvas.drawRoundRect(new RectF(bounds.left, bounds.top, bounds.right, bounds.bottom), f, f, this.f38a);
        float B = f - this.c.B(4.0f);
        this.f38a.setColor(-1);
        canvas.drawCircle(this.b ? (bounds.left + width) - f : bounds.left + f, bounds.top + f, B, this.f38a);
    }

    @Override // android.graphics.drawable.Drawable
    public int getOpacity() {
        return -3;
    }

    @Override // android.graphics.drawable.Drawable
    public void setAlpha(int i) {
    }

    @Override // android.graphics.drawable.Drawable
    public void setColorFilter(ColorFilter colorFilter) {
    }
}
