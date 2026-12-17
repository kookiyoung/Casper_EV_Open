package casper.ev.open.app;

import android.content.Context;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/* renamed from: casper.ev.open.app.b, reason: case insensitive filesystem */
/* loaded from: classes.dex */
final class C0004b extends View {

    /* renamed from: a, reason: collision with root package name */
    final Paint f100a;
    final int b;
    float c;

    C0004b(Context context, int i) {
        super(context);
        this.f100a = new Paint(1);
        this.b = i;
        setLayerType(1, null);
    }

    void a(float f) {
        this.c = Math.max(0.0f, Math.min(1.0f, f));
        invalidate();
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        float width = getWidth();
        float height = getHeight();
        float f = height / 3.0f;
        float f2 = height / 2.0f;
        this.f100a.setMaskFilter(null);
        this.f100a.setColor(AbstractC0020f.l);
        float f3 = f / 2.0f;
        float f4 = f2 - f3;
        float f5 = f2 + f3;
        canvas.drawRoundRect(new RectF(0.0f, f4, width, f5), f3, f3, this.f100a);
        float f6 = this.c;
        if (f6 <= 0.0f) {
            return;
        }
        float max = Math.max(f, width * f6);
        this.f100a.setColor((this.b & 16777215) | 1879048192);
        this.f100a.setMaskFilter(new BlurMaskFilter(f, BlurMaskFilter.Blur.NORMAL));
        canvas.drawRoundRect(new RectF(0.0f, f2 - f, max, f2 + f), f, f, this.f100a);
        this.f100a.setMaskFilter(null);
        this.f100a.setColor(this.b);
        canvas.drawRoundRect(new RectF(0.0f, f4, max, f5), f3, f3, this.f100a);
    }
}
