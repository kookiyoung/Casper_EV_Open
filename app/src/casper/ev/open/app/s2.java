package casper.ev.open.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.LightingColorFilter;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.view.View;
import java.io.InputStream;

/* loaded from: classes.dex */
final class s2 extends View {
    private static Bitmap sBase;
    private static Bitmap sGlow;
    private static Bitmap sCore;

    int d = 0xFF38BDF8;
    float e = 0.90f;
    private int filterRgb = -1;

    private final Paint basePaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint corePaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Rect srcRect = new Rect();
    private final RectF dstRect = new RectF();

    s2(Context context) {
        super(context);
        ensureBitmaps(context);
        borderPaint.setStyle(Paint.Style.STROKE);
        updateGlowFilter();
    }

    private static Bitmap loadAsset(Context ctx, String name) {
        try {
            InputStream is = ctx.getAssets().open(name);
            try {
                BitmapFactory.Options opts = new BitmapFactory.Options();
                opts.inScaled = false;
                opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
                return BitmapFactory.decodeStream(is, null, opts);
            } finally {
                is.close();
            }
        } catch (Throwable unused) {
            return null;
        }
    }

    private static synchronized void ensureBitmaps(Context ctx) {
        if (sBase != null && !sBase.isRecycled()) {
            return;
        }
        sBase = loadAsset(ctx, "cabin_base.png");
        sGlow = loadAsset(ctx, "cabin_glow.png");
        sCore = loadAsset(ctx, "cabin_core.png");
    }

    private void updateGlowFilter() {
        int rgb = this.d & 0x00FFFFFF;
        if (rgb != filterRgb) {
            filterRgb = rgb;
            glowPaint.setColorFilter(new LightingColorFilter(rgb, 0));
        }
    }

    void l(int color, float brightness) {
        float b = Math.max(0.12f, Math.min(1.0f, brightness));
        if (color == this.d && Math.abs(b - this.e) < 0.02f) {
            return;
        }
        this.d = color;
        this.e = b;
        updateGlowFilter();
        if (isShown()) {
            invalidate();
        }
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0 || sBase == null) {
            return;
        }
        int bw = sBase.getWidth();
        int bh = sBase.getHeight();
        srcRect.set(0, 0, bw, bh);

        float scale = Math.min((float) w / bw, (float) h / bh);
        float dw = bw * scale;
        float dh = bh * scale;
        float dx = (w - dw) * 0.5f;
        float dy = (h - dh) * 0.5f;
        dstRect.set(dx, dy, dx + dw, dy + dh);

        canvas.drawBitmap(sBase, srcRect, dstRect, basePaint);

        if (sGlow != null) {
            glowPaint.setAlpha(Math.min(255, Math.round(255f * this.e)));
            canvas.drawBitmap(sGlow, srcRect, dstRect, glowPaint);
            int boost = Math.min(255, Math.round(115f * this.e));
            if (boost > 10) {
                glowPaint.setAlpha(boost);
                canvas.drawBitmap(sGlow, srcRect, dstRect, glowPaint);
            }
        }

        if (sCore != null) {
            corePaint.setAlpha(Math.min(255, Math.round(235f * this.e)));
            canvas.drawBitmap(sCore, srcRect, dstRect, corePaint);
        }

        float rad = 18f * scale;
        borderPaint.setStrokeWidth(Math.max(1.2f, 1.5f * scale));
        int rimAlpha = Math.round(130f * this.e);
        borderPaint.setColor((this.d & 0x00FFFFFF) | (rimAlpha << 24));
        dstRect.inset(1f, 1f);
        canvas.drawRoundRect(dstRect, rad, rad, borderPaint);
    }
}
