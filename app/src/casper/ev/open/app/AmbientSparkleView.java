package casper.ev.open.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.View;

/**
 * Refined (~14fps) ambient background layer using pre-baked textures:
 * - Soft Gaussian bokeh halo + bright pinpoint core + silky tapered 4-point star glint.
 * - Evenly distributed across the full canvas so every page looks cohesive.
 * - Other themes: slow-drifting luxury ambient sheen.
 */
final class AmbientSparkleView extends View {

    private static final int LIGHT_COUNT = 24;
    private static final int SNOW_COUNT = 18;

    private final String themeId;
    private final String sparkleMode;
    private final float density;
    private final Paint bmpPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint particlePaintA = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint particlePaintB = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF dstRect = new RectF();

    private boolean active = true;
    private int lastW = 0;
    private int lastH = 0;

    private Bitmap warmBokeh;
    private Bitmap warmStar;
    private Bitmap coolStar;
    private Bitmap snowBokeh;

    // Precomputed particle parameters (normalized 0..1 coordinates across full screen)
    private final float[] lightX = new float[LIGHT_COUNT];
    private final float[] lightY = new float[LIGHT_COUNT];
    private final float[] lightPhase = new float[LIGHT_COUNT];
    private final float[] lightSpeed = new float[LIGHT_COUNT];
    private final float[] lightSize = new float[LIGHT_COUNT];
    private final boolean[] lightWarm = new boolean[LIGHT_COUNT];

    private final float[] snowX = new float[SNOW_COUNT];
    private final float[] snowY = new float[SNOW_COUNT];
    private final float[] snowSpeedY = new float[SNOW_COUNT];
    private final float[] snowPhase = new float[SNOW_COUNT];
    private final float[] snowSize = new float[SNOW_COUNT];

    private RadialGradient sheenGradA;
    private RadialGradient sheenGradB;
    private float sheenRadiusA;
    private float sheenRadiusB;

    AmbientSparkleView(Context ctx, String themeId) {
        super(ctx);
        this.themeId = themeId != null ? themeId : "";
        ExternalThemeManager.ThemePack pack = ExternalThemeManager.get(this.themeId);
        this.sparkleMode = ("fun_xmas".equals(this.themeId))
                ? "xmas"
                : (pack != null ? pack.sparkleMode : "sheen");
        this.density = ctx.getResources().getDisplayMetrics().density;
        int tintA = (resolveAccentA(this.themeId) & 0x00FFFFFF) | 0xFF000000;
        int tintB = (resolveAccentB(this.themeId) & 0x00FFFFFF) | 0xFF000000;
        particlePaintA.setColorFilter(new PorterDuffColorFilter(tintA, PorterDuff.Mode.SRC_ATOP));
        particlePaintB.setColorFilter(new PorterDuffColorFilter(tintB, PorterDuff.Mode.SRC_ATOP));
        if ("xmas".equals(this.sparkleMode) || "particles".equals(this.sparkleMode)) {
            bakeTextures();
        }
        initParticles();
    }

    private void bakeTextures() {
        if (warmBokeh == null || warmBokeh.isRecycled()) {
            warmBokeh = createGaussianBokeh(64, 0xFFFFF4D6, 0xFFFFB74D);
        }
        if (warmStar == null || warmStar.isRecycled()) {
            warmStar = createStarGlint(64, 0xFFFFFFFF, 0xFFFFD580);
        }
        if (coolStar == null || coolStar.isRecycled()) {
            coolStar = createStarGlint(64, 0xFFFFFFFF, 0xFF93C5FD);
        }
        if (snowBokeh == null || snowBokeh.isRecycled()) {
            snowBokeh = createGaussianBokeh(32, 0xFFFFFFFF, 0xFFE2E8F0);
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if ("xmas".equals(this.sparkleMode) || "particles".equals(this.sparkleMode)) {
            bakeTextures();
        }
    }

    private static Bitmap createGaussianBokeh(int size, int coreRgb, int haloRgb) {
        Bitmap bm = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        int[] pixels = new int[size * size];
        float half = (size - 1) * 0.5f;
        int cr = (coreRgb >> 16) & 0xFF;
        int cg = (coreRgb >> 8) & 0xFF;
        int cb = coreRgb & 0xFF;
        int hr = (haloRgb >> 16) & 0xFF;
        int hg = (haloRgb >> 8) & 0xFF;
        int hb = haloRgb & 0xFF;

        for (int y = 0; y < size; y++) {
            float dy = (y - half) / half;
            for (int x = 0; x < size; x++) {
                float dx = (x - half) / half;
                float d2 = dx * dx + dy * dy;
                if (d2 >= 1.0f) {
                    pixels[y * size + x] = 0;
                    continue;
                }
                float edgeFade = 1.0f - d2;
                float falloff = (float) Math.exp(-4.6f * d2) * edgeFade * edgeFade;
                float coreMix = (float) Math.exp(-16.0f * d2);
                int r = Math.min(255, Math.round(hr + (cr - hr) * coreMix));
                int g = Math.min(255, Math.round(hg + (cg - hg) * coreMix));
                int b = Math.min(255, Math.round(hb + (cb - hb) * coreMix));
                int a = Math.min(255, Math.round(255f * falloff));
                pixels[y * size + x] = (a << 24) | (r << 16) | (g << 8) | b;
            }
        }
        bm.setPixels(pixels, 0, size, 0, 0, size, size);
        return bm;
    }

    /**
     * Pre-bakes a silky 4-point tapered star flare + crisp pinpoint core + soft halo.
     */
    private static Bitmap createStarGlint(int size, int coreRgb, int haloRgb) {
        Bitmap bm = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        int[] pixels = new int[size * size];
        float half = (size - 1) * 0.5f;
        int cr = (coreRgb >> 16) & 0xFF;
        int cg = (coreRgb >> 8) & 0xFF;
        int cb = coreRgb & 0xFF;
        int hr = (haloRgb >> 16) & 0xFF;
        int hg = (haloRgb >> 8) & 0xFF;
        int hb = haloRgb & 0xFF;

        for (int y = 0; y < size; y++) {
            float dy = (y - half) / half;
            float ay = Math.abs(dy);
            for (int x = 0; x < size; x++) {
                float dx = (x - half) / half;
                float ax = Math.abs(dx);
                float d2 = dx * dx + dy * dy;
                if (d2 >= 1.0f) {
                    pixels[y * size + x] = 0;
                    continue;
                }
                float edgeFade = 1.0f - d2;
                float halo = (float) Math.exp(-5.2f * d2) * 0.55f;
                float core = (float) Math.exp(-34.0f * d2);
                // Silky tapered 4-point rays (sharp near center, fading smoothly to tips)
                float rayH = (float) Math.exp(-ay * 18.0f) * (float) Math.exp(-ax * 3.2f);
                float rayV = (float) Math.exp(-ax * 18.0f) * (float) Math.exp(-ay * 3.2f);
                float rays = Math.max(rayH, rayV) * 0.92f;

                float intensity = Math.min(1.0f, (halo + core + rays) * edgeFade);
                float coreMix = Math.min(1.0f, core + rays * 0.75f);

                int r = Math.min(255, Math.round(hr + (cr - hr) * coreMix));
                int g = Math.min(255, Math.round(hg + (cg - hg) * coreMix));
                int b = Math.min(255, Math.round(hb + (cb - hb) * coreMix));
                int a = Math.min(255, Math.round(255f * intensity));
                pixels[y * size + x] = (a << 24) | (r << 16) | (g << 8) | b;
            }
        }
        bm.setPixels(pixels, 0, size, 0, 0, size, size);
        return bm;
    }

    private void initParticles() {
        long seed = 20261225L;
        for (int i = 0; i < LIGHT_COUNT; i++) {
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            float rx = (seed % 1000) / 1000f;
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            float ry = (seed % 1000) / 1000f;

            // Balanced full-screen distribution so every page (0..8) looks cohesive
            lightX[i] = 0.06f + rx * 0.88f;
            lightY[i] = 0.06f + ry * 0.84f;
            lightWarm[i] = (i % 3 != 0);
            lightSize[i] = (12f + (i % 4) * 4.5f) * density;
            lightSpeed[i] = 1.2f + (i % 5) * 0.38f;
            lightPhase[i] = i * 1.13f;
        }

        for (int i = 0; i < SNOW_COUNT; i++) {
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            snowX[i] = 0.04f + ((seed % 920) / 1000f);
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            snowY[i] = (seed % 1000) / 1000f;
            snowSpeedY[i] = 0.014f + (i % 4) * 0.005f;
            snowPhase[i] = i * 1.23f;
            snowSize[i] = (4.0f + (i % 3) * 2.0f) * density;
        }
    }

    void setActive(boolean active) {
        if (this.active == active) return;
        this.active = active;
        if (active) {
            postInvalidate();
        }
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        lastW = w;
        lastH = h;
        if (w <= 0 || h <= 0) return;

        int accentA = resolveAccentA(themeId);
        int accentB = resolveAccentB(themeId);
        sheenRadiusA = w * 0.44f;
        sheenRadiusB = w * 0.36f;
        sheenGradA = new RadialGradient(0f, 0f, sheenRadiusA,
                new int[]{accentA, 0x00000000}, new float[]{0f, 1f}, Shader.TileMode.CLAMP);
        sheenGradB = new RadialGradient(0f, 0f, sheenRadiusB,
                new int[]{accentB, 0x00000000}, new float[]{0f, 1f}, Shader.TileMode.CLAMP);
    }

    private static int resolveAccentA(String id) {
        ExternalThemeManager.ThemePack pack = ExternalThemeManager.get(id);
        if (pack != null) return pack.sparkleAccentA;
        if ("lux_lounge".equals(id)) return 0x2AE2B98B;
        if ("lux_bmw".equals(id)) return 0x2638BDF8;
        if ("lux_mbux".equals(id)) return 0x24A855F7;
        if ("lux_porsche".equals(id)) return 0x22F59E0B;
        if ("lux_audi".equals(id)) return 0x22F43F5E;
        if ("rivian".equals(id)) return 0x2434D399;
        return 0x2260A5FA;
    }

    private static int resolveAccentB(String id) {
        ExternalThemeManager.ThemePack pack = ExternalThemeManager.get(id);
        if (pack != null) return pack.sparkleAccentB;
        if ("lux_lounge".equals(id)) return 0x1ED49A6A;
        if ("lux_bmw".equals(id)) return 0x1E818CF8;
        if ("lux_mbux".equals(id)) return 0x1E38BDF8;
        if ("lux_porsche".equals(id)) return 0x1EE2E8F0;
        if ("lux_audi".equals(id)) return 0x1E94A3B8;
        if ("rivian".equals(id)) return 0x1EFBBF24;
        return 0x1E38BDF8;
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (visibility == VISIBLE && active && !"none".equals(this.sparkleMode)) {
            postInvalidateDelayed(70L);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (lastW <= 0 || lastH <= 0 || !active || !isShown()) return;
        if ("none".equals(this.sparkleMode)) return;

        float t = SystemClock.uptimeMillis() * 0.001f;
        if ("fun_xmas".equals(themeId)) {
            drawXmasSparkles(canvas, t);
        } else if ("particles".equals(this.sparkleMode)) {
            drawLuxuryParticles(canvas, t);
        } else {
            drawThemeSheen(canvas, t);
        }

        if (active && getWindowVisibility() == VISIBLE && isShown()) {
            postInvalidateDelayed(70L);
        }
    }

    private void drawLuxuryParticles(Canvas canvas, float t) {
        if (warmBokeh == null || warmStar == null) return;
        int count = Math.min(16, LIGHT_COUNT);
        for (int i = 0; i < count; i++) {
            float wave = 0.5f + 0.5f * (float) Math.sin(t * (lightSpeed[i] * 0.65f) + lightPhase[i]);
            float twinkle = wave * wave * wave;

            float cx = lightX[i] * lastW;
            float cy = (lightY[i] - (t * 0.005f * (0.6f + (i % 3) * 0.25f))) % 1.0f;
            if (cy < 0f) cy += 1.0f;
            cy *= lastH;
            float half = lightSize[i] * (0.65f + 0.35f * wave);

            Paint p = lightWarm[i] ? particlePaintA : particlePaintB;
            int haloAlpha = Math.round(14 + 54 * wave);
            dstRect.set(cx - half, cy - half, cx + half, cy + half);
            p.setAlpha(haloAlpha);
            canvas.drawBitmap(warmBokeh, null, dstRect, p);

            if (twinkle > 0.30f) {
                int glintAlpha = Math.round(125 * twinkle);
                float starHalf = half * (0.75f + 0.25f * twinkle);
                dstRect.set(cx - starHalf, cy - starHalf, cx + starHalf, cy + starHalf);
                p.setAlpha(glintAlpha);
                canvas.drawBitmap(warmStar, null, dstRect, p);
            }
        }
        particlePaintA.setAlpha(255);
        particlePaintB.setAlpha(255);
    }

    private void drawXmasSparkles(Canvas canvas, float t) {
        if (warmBokeh == null || warmStar == null || coolStar == null || snowBokeh == null) return;

        // 1) Full-screen soft bokeh + crisp star-glint peaks
        for (int i = 0; i < LIGHT_COUNT; i++) {
            float wave = 0.5f + 0.5f * (float) Math.sin(t * lightSpeed[i] + lightPhase[i]);
            float twinkle = wave * wave * wave; // sharper peak glint

            float cx = lightX[i] * lastW;
            float cy = lightY[i] * lastH;
            float half = lightSize[i] * (0.75f + 0.45f * wave);

            // Soft ambient halo underneath
            int haloAlpha = Math.round(18 + 75 * wave);
            dstRect.set(cx - half, cy - half, cx + half, cy + half);
            bmpPaint.setAlpha(haloAlpha);
            canvas.drawBitmap(warmBokeh, null, dstRect, bmpPaint);

            // Crisp silky 4-point star glint + pinpoint core at peak
            if (twinkle > 0.22f) {
                int glintAlpha = Math.round(190 * twinkle);
                float starHalf = half * (0.85f + 0.35f * twinkle);
                dstRect.set(cx - starHalf, cy - starHalf, cx + starHalf, cy + starHalf);
                bmpPaint.setAlpha(glintAlpha);
                canvas.drawBitmap(lightWarm[i] ? warmStar : coolStar, null, dstRect, bmpPaint);
            }
        }

        // 2) Soft-focus drifting snowflakes
        for (int i = 0; i < SNOW_COUNT; i++) {
            float fy = (snowY[i] + t * snowSpeedY[i]) % 1.0f;
            float fx = snowX[i] + 0.012f * (float) Math.sin(t * 0.75f + snowPhase[i]);
            float shimmer = 0.45f + 0.55f * (float) Math.sin(t * 1.4f + snowPhase[i]);
            int alpha = Math.round(30 + 75 * shimmer);

            float half = snowSize[i];
            float cx = fx * lastW;
            float cy = fy * lastH;
            dstRect.set(cx - half, cy - half, cx + half, cy + half);
            bmpPaint.setAlpha(alpha);
            canvas.drawBitmap(snowBokeh, null, dstRect, bmpPaint);
        }
        bmpPaint.setAlpha(255);
    }

    private void drawThemeSheen(Canvas canvas, float t) {
        if (sheenGradA == null || sheenGradB == null) return;

        float ax = lastW * (0.28f + 0.44f * (0.5f + 0.5f * (float) Math.sin(t * 0.26f)));
        float ay = lastH * (0.24f + 0.42f * (0.5f + 0.5f * (float) Math.cos(t * 0.21f)));
        glowPaint.setShader(sheenGradA);
        canvas.save();
        canvas.translate(ax, ay);
        canvas.drawCircle(0f, 0f, sheenRadiusA, glowPaint);
        canvas.restore();

        float bx = lastW * (0.72f - 0.40f * (0.5f + 0.5f * (float) Math.cos(t * 0.23f)));
        float by = lastH * (0.70f - 0.38f * (0.5f + 0.5f * (float) Math.sin(t * 0.18f)));
        glowPaint.setShader(sheenGradB);
        canvas.save();
        canvas.translate(bx, by);
        canvas.drawCircle(0f, 0f, sheenRadiusB, glowPaint);
        canvas.restore();

        glowPaint.setShader(null);
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (warmBokeh != null) { warmBokeh.recycle(); warmBokeh = null; }
        if (warmStar != null) { warmStar.recycle(); warmStar = null; }
        if (coolStar != null) { coolStar.recycle(); coolStar = null; }
        if (snowBokeh != null) { snowBokeh.recycle(); snowBokeh = null; }
    }
}
