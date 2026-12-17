package casper.ev.open.app;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

/* renamed from: casper.ev.open.app.d0, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class C0013d0 extends Drawable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ RectF f109a;
    final /* synthetic */ Bitmap b;
    final /* synthetic */ BitmapShader c;
    final /* synthetic */ int d;
    final /* synthetic */ Paint e;
    final /* synthetic */ StatusActivity f;

    C0013d0(StatusActivity statusActivity, RectF rectF, Bitmap bitmap, BitmapShader bitmapShader, int i, Paint paint) {
        this.f = statusActivity;
        this.f109a = rectF;
        this.b = bitmap;
        this.c = bitmapShader;
        this.d = i;
        this.e = paint;
    }

    @Override // android.graphics.drawable.Drawable
    public void draw(Canvas canvas) {
        RectF rectF = this.f109a;
        int i = this.d;
        canvas.drawRoundRect(rectF, i, i, this.e);
    }

    @Override // android.graphics.drawable.Drawable
    public int getOpacity() {
        return -3;
    }

    @Override // android.graphics.drawable.Drawable
    public void onBoundsChange(Rect rect) {
        this.f109a.set(rect);
        float max = Math.max(rect.width() / this.b.getWidth(), rect.height() / this.b.getHeight());
        Matrix matrix = new Matrix();
        matrix.setScale(max, max);
        matrix.postTranslate((rect.width() - (this.b.getWidth() * max)) / 2.0f, (rect.height() - (this.b.getHeight() * max)) / 2.0f);
        this.c.setLocalMatrix(matrix);
    }

    @Override // android.graphics.drawable.Drawable
    public void setAlpha(int i) {
        this.e.setAlpha(i);
    }

    @Override // android.graphics.drawable.Drawable
    public void setColorFilter(ColorFilter colorFilter) {
        this.e.setColorFilter(colorFilter);
    }
}
