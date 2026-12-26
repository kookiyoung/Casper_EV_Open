package casper.ev.open.app;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import java.util.Random;

/* renamed from: casper.ev.open.app.o2, reason: case insensitive filesystem */
/* loaded from: classes.dex */
final class C0059o2 extends Drawable {

    /* renamed from: a, reason: collision with root package name */
    static volatile android.content.res.AssetManager sAssets = null;
    final String f154a;
    final float b;
    final Paint c = new Paint(1);
    final Paint bmpPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    final Path d = new Path();
    private Bitmap cachedBmp;
    private int cachedW = -1;
    private int cachedH = -1;
    private int currentPage = 0;
    private int cachedPage = -1;
    private final Rect offRect = new Rect();
    private final Rect srcRect = new Rect();

    void releaseCache() {
        if (this.cachedBmp != null && !this.cachedBmp.isRecycled()) {
            this.cachedBmp.recycle();
        }
        this.cachedBmp = null;
        this.cachedW = -1;
        this.cachedH = -1;
        this.cachedPage = -1;
    }

    void setPage(int page) {
        int p = Math.max(0, Math.min(10, page));
        if (p != this.currentPage) {
            this.currentPage = p;
            invalidateSelf();
        }
    }

    private static void computeCenterCropRect(int srcW, int srcH, int dstW, int dstH, Rect out) {
        if (srcW <= 0 || srcH <= 0 || dstW <= 0 || dstH <= 0) {
            out.set(0, 0, Math.max(0, srcW), Math.max(0, srcH));
            return;
        }
        float srcAspect = (float) srcW / (float) srcH;
        float dstAspect = (float) dstW / (float) dstH;
        if (Math.abs(srcAspect - dstAspect) < 0.01f) {
            out.set(0, 0, srcW, srcH);
            return;
        }
        if (srcAspect > dstAspect) {
            int cropW = Math.max(1, Math.round(srcH * dstAspect));
            int left = (srcW - cropW) / 2;
            out.set(left, 0, left + cropW, srcH);
        } else {
            int cropH = Math.max(1, Math.round(srcW / dstAspect));
            int top = (srcH - cropH) / 2;
            out.set(0, top, srcW, top + cropH);
        }
    }

    private void drawVignette(Canvas canvas, Rect bounds, float height, float alpha) {
        if (alpha <= 0.01f) {
            return;
        }
        int edgeA = Math.min(255, Math.max(0, Math.round(alpha * 255f)));
        int midA = Math.round(edgeA * 0.35f);
        int edgeCol = edgeA << 24;
        int midCol = midA << 24;
        this.c.setShader(new LinearGradient(0f, 0f, 0f, height,
                new int[]{edgeCol, midCol, edgeCol},
                new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawRect(bounds, this.c);
        this.c.setShader(null);
    }

    C0059o2(String str, float f) {
        this.f154a = str;
        this.b = f;
    }

    static int a(int i, int i2, int i3, int i4) {
        return (i << 16) | (i4 << 24) | (i2 << 8) | i3;
    }

    @Override // android.graphics.drawable.Drawable
    public void draw(Canvas canvas) {
        Rect bounds = getBounds();
        int bw = bounds.width();
        int bh = bounds.height();
        if (bw <= 0 || bh <= 0) {
            return;
        }
        if (this.cachedBmp == null || this.cachedW != bw || this.cachedH != bh || this.cachedPage != this.currentPage || this.cachedBmp.isRecycled()) {
            try {
                if (this.cachedBmp != null && !this.cachedBmp.isRecycled()) {
                    this.cachedBmp.recycle();
                }
                this.cachedBmp = Bitmap.createBitmap(bw, bh, Bitmap.Config.RGB_565);
                this.cachedW = bw;
                this.cachedH = bh;
                this.cachedPage = this.currentPage;
                Canvas off = new Canvas(this.cachedBmp);
                this.offRect.set(0, 0, bw, bh);
                renderBackground(off, this.offRect);
            } catch (Throwable unused) {
                this.cachedBmp = null;
                renderBackground(canvas, bounds);
                return;
            }
        }
        canvas.drawBitmap(this.cachedBmp, bounds.left, bounds.top, null);
    }

    private void renderBackground(Canvas canvas, Rect bounds) {
        int i = 0;
        int i2 = 3;
        float width = bounds.width();
        float height = bounds.height();
        Paint paint = this.c;
        Paint.Style style = Paint.Style.FILL;
        paint.setStyle(style);

        int pg = this.currentPage % 9;
        float t = pg / 8.0f;

        // 0) External theme packs & SD/asset image overrides (0..10 pages). "fun_xmas" is protected.
        if (!ExternalThemeManager.isProtectedId(this.f154a)) {
            ExternalThemeManager.ThemePack extPack = ExternalThemeManager.get(this.f154a);
            if (extPack != null) {
                int[] gradCols = (extPack.fallbackGradient != null && extPack.fallbackGradient.length >= 2)
                        ? extPack.fallbackGradient
                        : new int[]{0xFF0A0F18, 0xFF06080E};
                this.c.setShader(new LinearGradient(0f, 0f, width, height, gradCols, null, Shader.TileMode.CLAMP));
                canvas.drawRect(bounds, this.c);
                this.c.setShader(null);
                Bitmap extPic = ExternalThemeManager.decodePageBitmap(
                        sAssets, this.f154a, this.currentPage, bounds.width(), bounds.height());
                if (extPic != null) {
                    computeCenterCropRect(extPic.getWidth(), extPic.getHeight(), bounds.width(), bounds.height(), this.srcRect);
                    canvas.drawBitmap(extPic, this.srcRect, bounds, this.bmpPaint);
                    extPic.recycle();
                }
                drawVignette(canvas, bounds, height, extPack.vignetteAlpha);
                return;
            }
            Bitmap imgOverride = ExternalThemeManager.decodePageBitmap(
                    sAssets, this.f154a, this.currentPage, bounds.width(), bounds.height());
            if (imgOverride != null) {
                computeCenterCropRect(imgOverride.getWidth(), imgOverride.getHeight(), bounds.width(), bounds.height(), this.srcRect);
                canvas.drawBitmap(imgOverride, this.srcRect, bounds, this.bmpPaint);
                imgOverride.recycle();
                drawVignette(canvas, bounds, height, 0.30f);
                return;
            }
        }

        // 1) Bavarian Glass (OS 9): per-page sweeping sapphire/cyan volumetric light blades & focal glows
        if (this.f154a.equals("lux_bmw")) {
            int[] secCols = {0x6638BDF8, 0x6A0EA5E9, 0x6260A5FA, 0x6410B981, 0x626366F1, 0x682DD4BF, 0x6A818CF8, 0x6638BDF8, 0x5894A3B8};
            float gx1 = width * (0.78f - t * 0.56f);
            float gy1 = height * (0.14f + ((pg % 3) * 0.28f));
            float gx2 = width * (0.14f + t * 0.68f);
            float gy2 = height * (0.86f - ((pg % 2) * 0.50f));
            this.c.setShader(new LinearGradient(0f, 0f, width, height, new int[]{0xFF070E1F, 0xFF0C1A36, 0xFF050914}, new float[]{0f, 0.52f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawRect(bounds, this.c);
            this.c.setShader(new RadialGradient(gx1, gy1, width * 0.58f, new int[]{secCols[pg], 0x261D4ED8, 0x00000000}, new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawRect(bounds, this.c);
            this.c.setShader(new RadialGradient(gx2, gy2, width * 0.48f, new int[]{0x482563EB, 0x00000000}, null, Shader.TileMode.CLAMP));
            canvas.drawRect(bounds, this.c);
            float bx = width * (0.12f + t * 0.56f);
            float bw2 = width * 0.28f;
            float skew = width * ((pg % 2 == 0) ? -0.24f : 0.22f);
            this.d.reset();
            this.d.moveTo(bx, 0f);
            this.d.lineTo(bx + bw2, 0f);
            this.d.lineTo(bx + bw2 + skew, height);
            this.d.lineTo(bx + skew, height);
            this.d.close();
            this.c.setShader(new LinearGradient(bx, 0f, bx + bw2 + skew, height, new int[]{0x3838BDF8, 0x1860A5FA, 0x00000000}, new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawPath(this.d, this.c);
            this.c.setShader(null);
            this.c.setStyle(Paint.Style.STROKE);
            this.c.setStrokeWidth(Math.max(1.2f, this.b * 1.2f));
            this.c.setColor(0x4438BDF8);
            canvas.drawLine(bx + bw2, 0f, bx + bw2 + skew, height, this.c);
            this.c.setColor(0x2893C5FD);
            canvas.drawLine(bx, 0f, bx + skew, height, this.c);
            this.c.setStyle(style);
            return;
        }

        // 2) Hyper Aurora (Zero-Layer): per-page drifting tri-color violet/magenta/cyan aurora & starfield
        if (this.f154a.equals("lux_mbux")) {
            this.c.setColor(0xFF050610);
            canvas.drawRect(bounds, this.c);
            float ax1 = width * (0.18f + ((pg * 0.14f) % 0.70f));
            float ay1 = height * (0.18f + ((pg % 3) * 0.28f));
            float ax2 = width * (0.84f - ((pg * 0.12f) % 0.66f));
            float ay2 = height * (0.22f + (((pg + 1) % 3) * 0.28f));
            float ax3 = width * (0.50f + (float) Math.sin(pg * 1.1) * 0.34f);
            float ay3 = height * (0.86f - ((pg % 2) * 0.58f));
            this.c.setShader(new RadialGradient(ax1, ay1, width * 0.58f, new int[]{0x64A855F7, 0x266D28D9, 0x00000000}, new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawRect(bounds, this.c);
            this.c.setShader(new RadialGradient(ax2, ay2, width * 0.54f, new int[]{0x5422D3EE, 0x200EA5E9, 0x00000000}, new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawRect(bounds, this.c);
            this.c.setShader(new RadialGradient(ax3, ay3, width * 0.50f, new int[]{0x48E879F9, 0x00000000}, null, Shader.TileMode.CLAMP));
            canvas.drawRect(bounds, this.c);
            this.c.setShader(null);
            Random rnd = new Random(42L + pg * 19L);
            for (int st = 0; st < 110; st++) {
                this.c.setColor(a(235, 225, 255, rnd.nextInt(110) + 30));
                canvas.drawCircle(rnd.nextFloat() * width, rnd.nextFloat() * height, (rnd.nextFloat() * 0.9f + 0.3f) * this.b, this.c);
            }
            return;
        }

        // 3) Sport Chrono (Gold): carbon obsidian + per-page shifting champagne-gold horizon & sport arc
        if (this.f154a.equals("lux_porsche")) {
            this.c.setShader(new LinearGradient(0f, 0f, 0f, height, new int[]{0xFF10131A, 0xFF090B0F, 0xFF050608}, new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawRect(bounds, this.c);
            float sx = width * (0.16f + t * 0.68f);
            float sy = (pg % 2 == 0) ? 0f : height;
            this.c.setShader(new RadialGradient(sx, sy, width * 0.64f, new int[]{0x54F59E0B, 0x1E92400E, 0x00000000}, new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawRect(bounds, this.c);
            this.c.setShader(null);
            this.c.setStyle(Paint.Style.STROKE);
            this.c.setStrokeWidth(Math.max(1f, this.b * 0.8f));
            this.c.setColor(0x14FFFFFF);
            float step = Math.max(14f, this.b * 18f);
            float slope = (pg % 2 == 0) ? 0.55f : -0.55f;
            for (float x = -height; x < width + height; x += step) {
                canvas.drawLine(x, 0f, x + height * slope, height, this.c);
            }
            this.c.setStrokeWidth(Math.max(1.5f, this.b * 1.6f));
            this.c.setColor(0x66F59E0B);
            canvas.drawLine(0f, this.b * 2f, width, this.b * 2f, this.c);
            this.c.setColor(0x38F59E0B);
            canvas.drawCircle(sx, height * 0.5f, height * (0.36f + (pg % 3) * 0.10f), this.c);
            this.c.setStyle(style);
            return;
        }

        // 4) Virtual Cockpit (Red): graphite tech grid + per-page crimson sport underglow & kinetic accents
        if (this.f154a.equals("lux_audi")) {
            this.c.setShader(new LinearGradient(0f, 0f, 0f, height, new int[]{0xFF0F131C, 0xFF080A0F}, null, Shader.TileMode.CLAMP));
            canvas.drawRect(bounds, this.c);
            float rx = width * (0.18f + t * 0.64f);
            float ry = (pg % 2 == 0) ? height * 1.02f : height * 0.04f;
            this.c.setShader(new RadialGradient(rx, ry, width * 0.62f, new int[]{0x64F43F5E, 0x249F1239, 0x00000000}, new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawRect(bounds, this.c);
            this.c.setShader(new RadialGradient(width - rx, height - ry, width * 0.44f, new int[]{0x3238BDF8, 0x00000000}, null, Shader.TileMode.CLAMP));
            canvas.drawRect(bounds, this.c);
            this.c.setShader(null);
            this.c.setStyle(Paint.Style.STROKE);
            this.c.setStrokeWidth(Math.max(1f, this.b * 0.8f));
            this.c.setColor(0x12FFFFFF);
            float gStep = Math.max(36f, this.b * 44f);
            float offX = (pg * 11f) % gStep;
            for (float gx = offX; gx < width; gx += gStep) {
                canvas.drawLine(gx, 0f, gx, height, this.c);
            }
            for (float gy = 0f; gy < height; gy += gStep) {
                canvas.drawLine(0f, gy, width, gy, this.c);
            }
            this.c.setStrokeWidth(Math.max(1.5f, this.b * 1.6f));
            this.c.setColor(0x52F43F5E);
            canvas.drawLine(rx - width * 0.18f, height, rx + width * 0.12f, 0f, this.c);
            this.c.setStyle(style);
            return;
        }

        // 6) Christmas (9-page Winter Night Holiday): per-page winter night artwork (xmas_0..8.jpg)
        if (this.f154a.equals("fun_xmas")) {
            this.c.setShader(new LinearGradient(0f, 0f, width, height, new int[]{0xFF071A14, 0xFF0C2A1F, 0xFF05110D}, new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawRect(bounds, this.c);
            this.c.setShader(null);
            if (sAssets != null) {
                try {
                    java.io.InputStream is = sAssets.open("xmas_" + (this.currentPage % 9) + ".jpg");
                    try {
                        android.graphics.BitmapFactory.Options opts = new android.graphics.BitmapFactory.Options();
                        opts.inPreferredConfig = Bitmap.Config.RGB_565;
                        Bitmap pic = android.graphics.BitmapFactory.decodeStream(is, null, opts);
                        if (pic != null) {
                            this.srcRect.set(0, 0, pic.getWidth(), pic.getHeight());
                            canvas.drawBitmap(pic, this.srcRect, bounds, this.bmpPaint);
                            pic.recycle();
                        }
                    } finally {
                        is.close();
                    }
                } catch (Throwable unused) {
                }
            }
            // Subtle warm winter-night vignette so white/gold typography stays crisp on every page
            this.c.setShader(new LinearGradient(0f, 0f, width, height, new int[]{0x2E040D0A, 0x10040D0A, 0x26040D0A}, new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawRect(bounds, this.c);
            this.c.setShader(null);
            return;
        }

        // 5) Atelier Lounge (Bronze): warm dark espresso + per-page architectural rose-gold cove lighting
        if (this.f154a.equals("lux_lounge")) {
            this.c.setShader(new LinearGradient(0f, 0f, width, height, new int[]{0xFF1A1410, 0xFF120E0B, 0xFF0B0807}, new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawRect(bounds, this.c);
            float lx1 = width * (0.18f + t * 0.64f);
            float ly1 = height * (0.14f + ((pg % 3) * 0.28f));
            float lx2 = width * (0.86f - t * 0.62f);
            float ly2 = height * (0.84f - ((pg % 2) * 0.50f));
            this.c.setShader(new RadialGradient(lx1, ly1, width * 0.64f, new int[]{0x5CE2B98B, 0x229A6B42, 0x00000000}, new float[]{0f, 0.52f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawRect(bounds, this.c);
            this.c.setShader(new RadialGradient(lx2, ly2, width * 0.50f, new int[]{0x46D49A6A, 0x00000000}, null, Shader.TileMode.CLAMP));
            canvas.drawRect(bounds, this.c);
            this.c.setShader(null);
            this.c.setStyle(Paint.Style.STROKE);
            this.c.setStrokeWidth(Math.max(1.4f, this.b * 1.4f));
            this.c.setColor(0x38E2B98B);
            canvas.drawCircle(lx1, ly1, height * 0.48f, this.c);
            this.c.setStyle(style);
            return;
        }
        if (this.f154a.equals("ccnc")) {
            Paint paint2 = this.c;
            Shader.TileMode tileMode = Shader.TileMode.CLAMP;
            paint2.setShader(new RadialGradient(width * 0.62f, height * 0.05f, width * 0.85f, new int[]{-14800050, -16051936, -16447732}, new float[]{0.0f, 0.55f, 1.0f}, tileMode));
            canvas.drawRect(bounds, this.c);
            this.c.setShader(new RadialGradient(width * 0.8f, height * 0.35f, height * 0.9f, new int[]{1077963456, 0}, (float[]) null, tileMode));
            canvas.drawRect(bounds, this.c);
            this.c.setShader(null);
            Random random = new Random(7L);
            for (int i3 = 0; i3 < 220; i3++) {
                float nextFloat = random.nextFloat() * width;
                float nextFloat2 = random.nextFloat() * height;
                float nextFloat3 = ((random.nextFloat() * 1.2f) + 0.4f) * this.b;
                this.c.setColor(a(255, 255, 255, random.nextInt(170) + 40));
                canvas.drawCircle(nextFloat, nextFloat2, nextFloat3, this.c);
            }
            return;
        }
        if (this.f154a.equals("cc2")) {
            this.c.setColor(-16447733);
            canvas.drawRect(bounds, this.c);
            Random random2 = new Random(23L);
            float f = 0.62f * width;
            float f2 = (-height) * 0.1f;
            float f3 = width * 0.18f;
            float f4 = 1.1f * height;
            int i4 = 0;
            while (i4 < 46) {
                float f5 = i4 / 45.0f;
                float nextFloat4 = f + ((f3 - f) * f5) + ((random2.nextFloat() - 0.5f) * width * 0.12f);
                float nextFloat5 = f2 + ((f4 - f2) * f5) + ((random2.nextFloat() - 0.5f) * height * 0.08f);
                float nextFloat6 = ((random2.nextFloat() * 0.22f) + 0.18f) * height;
                int i5 = random2.nextInt(i2) == 0 ? 445291448 : random2.nextInt(2) == 0 ? 342785950 : 280017096;
                this.c.setShader(new RadialGradient(nextFloat4, nextFloat5, nextFloat6, i5, i5 & 16777215, Shader.TileMode.CLAMP));
                canvas.drawCircle(nextFloat4, nextFloat5, nextFloat6, this.c);
                i4++;
                i2 = 3;
            }
            this.c.setShader(null);
            for (int i6 = 0; i6 < 320; i6++) {
                float nextFloat7 = random2.nextFloat() * width;
                float nextFloat8 = random2.nextFloat() * height;
                float nextFloat9 = ((random2.nextFloat() * 1.0f) + 0.3f) * this.b;
                this.c.setColor(a(255, 255, 255, random2.nextInt(150) + 30));
                canvas.drawCircle(nextFloat7, nextFloat8, nextFloat9, this.c);
            }
            this.c.setShader(new RadialGradient(width * 0.45f, height * 0.45f, width * 0.75f, new int[]{0, 0, -1291845632}, new float[]{0.0f, 0.55f, 1.0f}, Shader.TileMode.CLAMP));
            canvas.drawRect(bounds, this.c);
            this.c.setShader(null);
            return;
        }
        if (!this.f154a.equals("rivian")) {
            if (this.f154a.equals("id7")) {
                this.c.setColor(-16777216);
                canvas.drawRect(bounds, this.c);
                this.c.setShader(new LinearGradient(0.0f, 0.0f, 0.0f, height * 0.4f, -16052716, -16777216, Shader.TileMode.CLAMP));
                canvas.drawRect(bounds, this.c);
                this.c.setShader(null);
                return;
            }
            Paint paint3 = this.c;
            Shader.TileMode tileMode2 = Shader.TileMode.CLAMP;
            paint3.setShader(new LinearGradient(0.0f, 0.0f, 0.0f, height, -15986138, -16513781, tileMode2));
            canvas.drawRect(bounds, this.c);
            this.d.reset();
            this.d.moveTo(width * 0.38f, height);
            this.d.lineTo(0.74f * width, 0.02f * height);
            this.d.lineTo(width, 0.0f);
            this.d.lineTo(width, height);
            this.d.close();
            float f6 = width * 0.45f;
            this.c.setShader(new LinearGradient(f6, height, width, 0.0f, new int[]{-15004890, -7460310, -2072006, -9819574}, new float[]{0.0f, 0.45f, 0.75f, 1.0f}, tileMode2));
            this.c.setAlpha(205);
            canvas.drawPath(this.d, this.c);
            this.c.setAlpha(255);
            this.d.reset();
            this.d.moveTo(width * 0.56f, height);
            this.d.lineTo(0.92f * width, 0.16f * height);
            this.d.lineTo(width, height * 0.5f);
            this.d.lineTo(width, height);
            this.d.close();
            this.c.setShader(new LinearGradient(width * 0.6f, height, width, height * 0.2f, -267775952, -1072158102, tileMode2));
            canvas.drawPath(this.d, this.c);
            this.c.setShader(null);
            this.c.setStyle(Paint.Style.STROKE);
            this.c.setStrokeWidth(this.b * 1.0f);
            this.c.setColor(1090493034);
            for (int i7 = 0; i7 < 26; i7++) {
                float f7 = i7 * 9 * this.b;
                canvas.drawLine((width * 0.8f) + f7, height, (f7 * 0.2f) + width, (height * 0.55f) + (f7 * 0.6f), this.c);
            }
            this.c.setStyle(Paint.Style.FILL);
            this.c.setShader(new LinearGradient(0.0f, 0.0f, f6, 0.0f, -234551536, 329488, Shader.TileMode.CLAMP));
            canvas.drawRect(bounds, this.c);
            this.c.setShader(null);
            return;
        }
        float f8 = height * 0.62f;
        this.c.setShader(new LinearGradient(0.0f, 0.0f, 0.0f, f8, -5259060, -2695967, Shader.TileMode.CLAMP));
        canvas.drawRect(bounds, this.c);
        this.c.setShader(null);
        this.c.setColor(-1652342);
        float f9 = height * 0.5f;
        float f10 = height * 0.36f;
        canvas.drawCircle(width * 0.8f, f9, f10, this.c);
        this.c.setColor(-5655108);
        this.d.reset();
        float f11 = width * 0.28f;
        this.d.moveTo(f11, f8);
        float f12 = width * 0.4f;
        this.d.quadTo(f12, f10, width * 0.52f, f9);
        float f13 = width * 0.7f;
        float f14 = height * 0.56f;
        this.d.quadTo(width * 0.6f, 0.4f * height, f13, f14);
        float f15 = 0.7f * height;
        this.d.lineTo(f13, f15);
        this.d.lineTo(f11, f15);
        this.d.close();
        canvas.drawPath(this.d, this.c);
        this.c.setColor(-6640998);
        this.d.reset();
        this.d.moveTo(0.0f, 0.58f * height);
        float f16 = width * 0.2f;
        this.d.quadTo(f16, f9, 0.42f * width, f8);
        this.d.quadTo(f13, f14, width, 0.64f * height);
        this.d.lineTo(width, height);
        this.d.lineTo(0.0f, height);
        this.d.close();
        canvas.drawPath(this.d, this.c);
        Paint paint4 = this.c;
        Paint.Style style2 = Paint.Style.STROKE;
        paint4.setStyle(style2);
        this.c.setStrokeWidth(this.b * 1.4f);
        this.c.setColor(855638016);
        canvas.drawPath(this.d, this.c);
        this.c.setStyle(style);
        this.c.setColor(-4669757);
        this.d.reset();
        float f17 = width * 0.38f;
        this.d.moveTo(f17, height);
        float f18 = width * 0.62f;
        float f19 = 0.66f * height;
        this.d.lineTo(f18, f19);
        this.d.lineTo(0.96f * width, f19);
        this.d.lineTo(1.05f * width, height);
        this.d.close();
        canvas.drawPath(this.d, this.c);
        this.c.setStyle(style2);
        this.c.setStrokeWidth(this.b * 1.4f);
        this.c.setColor(1073741824);
        canvas.drawPath(this.d, this.c);
        this.c.setColor(-8021884);
        this.c.setStyle(style);
        this.d.reset();
        this.d.moveTo(0.0f, 0.78f * height);
        this.d.quadTo(f16, height * 0.72f, f12, 0.84f * height);
        this.d.lineTo(width * 0.36f, height);
        this.d.lineTo(0.0f, height);
        this.d.close();
        canvas.drawPath(this.d, this.c);
        this.c.setStyle(style2);
        this.c.setStrokeWidth(this.b * 1.2f);
        this.c.setColor(-9534867);
        Random random3 = new Random(5L);
        for (int g = 0; g < 90; g++) {
            float nextFloat10 = random3.nextFloat() * width;
            float nextFloat11 = ((random3.nextFloat() * 0.28f) + 0.72f) * height;
            if (nextFloat10 > f17 && nextFloat10 < width * 1.0f) {
                float roadY = (nextFloat10 < f18 ? (((f18 - nextFloat10) / (0.24f * width)) * height) * 0.34f : 0.0f) + f19;
                if (nextFloat11 > roadY) {
                    continue;
                }
            }
            canvas.drawLine(nextFloat10, nextFloat11, ((random3.nextFloat() - 0.5f) * 6.0f * this.b) + nextFloat10, nextFloat11 - (((random3.nextFloat() * 10.0f) + 6.0f) * this.b), this.c);
        }
        this.c.setStyle(Paint.Style.FILL);
    }

    @Override // android.graphics.drawable.Drawable
    public int getOpacity() {
        return -1;
    }

    @Override // android.graphics.drawable.Drawable
    public void setAlpha(int i) {
    }

    @Override // android.graphics.drawable.Drawable
    public void setColorFilter(ColorFilter colorFilter) {
    }
}
