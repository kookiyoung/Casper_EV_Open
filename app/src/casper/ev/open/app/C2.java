package casper.ev.open.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.text.style.ReplacementSpan;

/* loaded from: classes.dex */
final class C2 extends ReplacementSpan {

    /* renamed from: a, reason: collision with root package name */
    final Drawable f12a;

    C2(Drawable drawable) {
        this.f12a = drawable;
    }

    @Override // android.text.style.ReplacementSpan
    public void draw(Canvas canvas, CharSequence charSequence, int i, int i2, float f, int i3, int i4, int i5, Paint paint) {
        Paint.FontMetricsInt fontMetricsInt = paint.getFontMetricsInt();
        canvas.save();
        canvas.translate(f, (i4 + ((fontMetricsInt.ascent + fontMetricsInt.descent) / 2.0f)) - (this.f12a.getBounds().height() / 2.0f));
        this.f12a.draw(canvas);
        canvas.restore();
    }

    @Override // android.text.style.ReplacementSpan
    public int getSize(Paint paint, CharSequence charSequence, int i, int i2, Paint.FontMetricsInt fontMetricsInt) {
        return this.f12a.getBounds().width();
    }
}
