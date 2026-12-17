package casper.ev.open.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.View;
import java.io.InputStream;

/* loaded from: classes.dex */
final class w2 extends View {
    static final int HVAC_OFF = 0;
    static final int HVAC_HEAT = 1;
    static final int HVAC_COOL = 2;
    static final int HVAC_VENT = 3;

    private static Bitmap sCarBmp;
    private static final float[] VENT_U = {0.215f, 0.455f, 0.548f, 0.785f};
    private static final float[] TEMP_STOPS = {5f, 11f, 17.5f, 22.5f, 26.5f, 30f};
    private static final int[] TEMP_COLORS = {
        0x2563EB, // <= 5C blue
        0x38BDF8, // ~11C sky
        0x22C55E, // ~17.5C green
        0xFACC15, // ~22.5C yellow
        0xF97316, // ~26.5C orange
        0xEF4444  // >= 30C red
    };

    // Original Casper EV Open 1.4 state fields
    boolean[] c = new boolean[4]; // FL, FR, RL, RR door open
    boolean d;                    // trunk open
    boolean e;                    // locked
    boolean f;                    // winDrv open
    boolean g;                    // winPas open
    boolean h;                    // sunroof open
    int[] i = {-1, -1, -1, -1};   // TPMS FL, FR, RL, RR (>0 warn)

    // Enhanced Casper X-ray state
    int hvacMode = HVAC_OFF;
    boolean hvacDriverOnly = false;
    boolean wheelHeat = false;
    int drvHeat = 0;
    int pasHeat = 0;
    int drvVent = 0;
    int pasVent = 0;
    float outsideTempC = Float.NaN;
    boolean headlamp = false;
    boolean highBeam = false;
    boolean brakeLight = false;
    boolean charging = false;
    boolean rearDefog = false;

    private int cachedAuraW = -1;
    private int cachedAuraH = -1;
    private int cachedAuraRgb = -1;

    private final Paint auraPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bmpPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint airPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Rect srcRect = new Rect();
    private final RectF dstRect = new RectF();
    private final RectF tmpRect = new RectF();
    private final Path beamPath = new Path();
    private final Path wavePath = new Path();

    w2(Context context) {
        super(context);
        ensureBitmap(context);
        auraPaint.setStyle(Paint.Style.FILL);
        fillPaint.setStyle(Paint.Style.FILL);
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeCap(Paint.Cap.ROUND);
        glowPaint.setStyle(Paint.Style.FILL);
        airPaint.setStyle(Paint.Style.STROKE);
        airPaint.setStrokeCap(Paint.Cap.ROUND);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setFakeBoldText(true);
    }

    private static synchronized void ensureBitmap(Context ctx) {
        if (sCarBmp != null && !sCarBmp.isRecycled()) {
            return;
        }
        try {
            InputStream is = ctx.getAssets().open("car_top_xray.png");
            try {
                BitmapFactory.Options opts = new BitmapFactory.Options();
                opts.inScaled = false;
                opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
                sCarBmp = BitmapFactory.decodeStream(is, null, opts);
            } finally {
                is.close();
            }
        } catch (Throwable unused) {
        }
    }

    private static int outsideTempRgb(float tempC) {
        if (tempC <= TEMP_STOPS[0]) return TEMP_COLORS[0];
        int last = TEMP_STOPS.length - 1;
        if (tempC >= TEMP_STOPS[last]) return TEMP_COLORS[last];
        for (int idx = 0; idx < last; idx++) {
            float t0 = TEMP_STOPS[idx];
            float t1 = TEMP_STOPS[idx + 1];
            if (tempC <= t1) {
                float frac = (tempC - t0) / (t1 - t0);
                int c0 = TEMP_COLORS[idx];
                int c1 = TEMP_COLORS[idx + 1];
                int r = Math.round(((c0 >> 16) & 0xFF) * (1f - frac) + ((c1 >> 16) & 0xFF) * frac);
                int gr = Math.round(((c0 >> 8) & 0xFF) * (1f - frac) + ((c1 >> 8) & 0xFF) * frac);
                int bl = Math.round((c0 & 0xFF) * (1f - frac) + (c1 & 0xFF) * frac);
                return (r << 16) | (gr << 8) | bl;
            }
        }
        return TEMP_COLORS[last];
    }

    void e(boolean[] zArr, boolean z, boolean z2) {
        this.c = zArr;
        this.d = z;
        this.e = z2;
        if (isShown()) {
            invalidate();
        }
    }

    void f(boolean z, boolean z2, boolean z3) {
        if (z == this.f && z2 == this.g && z3 == this.h) {
            return;
        }
        this.f = z;
        this.g = z2;
        this.h = z3;
        if (isShown()) {
            invalidate();
        }
    }

    void g(int[] iArr) {
        this.i = iArr;
        if (isShown()) {
            invalidate();
        }
    }

    void h(int hvacMode, boolean driverOnly, boolean wheelHeat,
           int drvHeat, int pasHeat, int drvVent, int pasVent,
           float outsideTempC, boolean headlamp, boolean highBeam,
           boolean brakeLight, boolean charging, boolean rearDefog) {
        boolean sameTemp = (Float.isNaN(outsideTempC) && Float.isNaN(this.outsideTempC))
                || Math.abs(outsideTempC - this.outsideTempC) < 0.2f;
        if (this.hvacMode == hvacMode && this.hvacDriverOnly == driverOnly
                && this.wheelHeat == wheelHeat && this.drvHeat == drvHeat
                && this.pasHeat == pasHeat && this.drvVent == drvVent
                && this.pasVent == pasVent && sameTemp
                && this.headlamp == headlamp && this.highBeam == highBeam
                && this.brakeLight == brakeLight && this.charging == charging
                && this.rearDefog == rearDefog) {
            return;
        }
        this.hvacMode = hvacMode;
        this.hvacDriverOnly = driverOnly;
        this.wheelHeat = wheelHeat;
        this.drvHeat = drvHeat;
        this.pasHeat = pasHeat;
        this.drvVent = drvVent;
        this.pasVent = pasVent;
        this.outsideTempC = outsideTempC;
        this.headlamp = headlamp;
        this.highBeam = highBeam;
        this.brakeLight = brakeLight;
        this.charging = charging;
        this.rearDefog = rearDefog;
        if (isShown()) {
            invalidate();
        }
    }

    private void ensureTempAuraShader(int w, int h, int rgb) {
        if (w == cachedAuraW && h == cachedAuraH && rgb == cachedAuraRgb) {
            return;
        }
        cachedAuraW = w;
        cachedAuraH = h;
        cachedAuraRgb = rgb;
        float radius = Math.max(w, h) * 0.58f;
        int cCenter = rgb | 0x36000000;
        int cMid = rgb | 0x2E000000;
        int cEdge = rgb | 0x05000000;
        auraPaint.setShader(new RadialGradient(
                w * 0.5f, h * 0.52f, Math.max(10f, radius),
                new int[]{cCenter, cMid, cEdge},
                new float[]{0f, 0.58f, 1f},
                Shader.TileMode.CLAMP));
    }

    private void drawBeamCone(Canvas canvas, float x0, float y0, float halfBase, float halfTop, float reachY, int color) {
        beamPath.reset();
        beamPath.moveTo(x0 - halfBase, y0);
        beamPath.lineTo(x0 - halfTop, reachY);
        beamPath.lineTo(x0 + halfTop, reachY);
        beamPath.lineTo(x0 + halfBase, y0);
        beamPath.close();
        glowPaint.setColor(color);
        canvas.drawPath(beamPath, glowPaint);
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }

        int bw = (sCarBmp != null) ? sCarBmp.getWidth() : 300;
        int bh = (sCarBmp != null) ? sCarBmp.getHeight() : 504;
        srcRect.set(0, 0, bw, bh);

        float maxH = h * 0.86f;
        float maxW = w * 0.88f;
        float scale = Math.min(maxW / bw, maxH / bh);
        float dw = bw * scale;
        float dh = bh * scale;
        float dx = (w - dw) * 0.5f;
        float dy = h * 0.08f + (maxH - dh) * 0.5f;
        dstRect.set(dx, dy, dx + dw, dy + dh);

        // 0) 20% semi-transparent outside temperature aura
        if (!Float.isNaN(outsideTempC) && outsideTempC > -60f) {
            int tempRgb = outsideTempRgb(outsideTempC);
            ensureTempAuraShader(w, h, tempRgb);
            tmpRect.set(0, 0, w, h);
            canvas.drawRoundRect(tmpRect, 14f, 14f, auraPaint);
        }

        boolean lowOn = headlamp || highBeam;
        float lampLX = dx + dw * 0.255f;
        float lampRX = dx + dw * 0.745f;
        float lampY = dy + dh * 0.036f;
        float lampR = dw * 0.048f;

        // 1) Headlamp / Highbeam forward cones
        if (lowOn) {
            float lowReachY = Math.max(2f, dy - dh * 0.10f);
            drawBeamCone(canvas, lampLX, dy + dh * 0.02f, lampR * 0.9f, lampR * 2.3f, lowReachY, 0x30FEF3C7);
            drawBeamCone(canvas, lampRX, dy + dh * 0.02f, lampR * 0.9f, lampR * 2.3f, lowReachY, 0x30FEF3C7);
        }
        if (highBeam) {
            float hiReachY = Math.max(1f, dy - dh * 0.16f);
            drawBeamCone(canvas, lampLX, dy + dh * 0.015f, lampR * 0.7f, lampR * 1.8f, hiReachY, 0x4C38BDF8);
            drawBeamCone(canvas, lampRX, dy + dh * 0.015f, lampR * 0.7f, lampR * 1.8f, hiReachY, 0x4C38BDF8);
        }

        // 2) Brake light ground glow
        if (brakeLight) {
            glowPaint.setColor(0x48EF4444);
            tmpRect.set(dx + dw * 0.14f, dy + dh * 0.94f, dx + dw * 0.86f, dy + dh * 1.03f);
            canvas.drawOval(tmpRect, glowPaint);
        }

        // 3) Casper X-ray top-view bitmap
        if (sCarBmp != null) {
            canvas.drawBitmap(sCarBmp, srcRect, dstRect, bmpPaint);
        }

        // 4) 1st-row seat heat (orange) / vent (cyan) pads (Casper has no 2nd-row seat heat/vent)
        drawSeatZone(canvas, dx + dw * 0.325f, dy + dh * 0.490f, dw * 0.180f, dh * 0.122f, drvHeat, drvVent);
        drawSeatZone(canvas, dx + dw * 0.675f, dy + dh * 0.490f, dw * 0.180f, dh * 0.122f, pasHeat, pasVent);

        // 5) Steering wheel heat glow
        if (wheelHeat) {
            float wx = dx + dw * 0.318f;
            float wy = dy + dh * 0.348f;
            float wr = dw * 0.088f;
            strokePaint.setStrokeWidth(Math.max(3.0f, dw * 0.024f));
            strokePaint.setColor(0x55FB923C);
            canvas.drawCircle(wx, wy, wr, strokePaint);
            strokePaint.setStrokeWidth(Math.max(1.6f, dw * 0.012f));
            strokePaint.setColor(0xFFF97316);
            canvas.drawCircle(wx, wy, wr, strokePaint);
        }

        // 6) HVAC airflow waves (heat=orange, cool=blue, vent=green)
        if (hvacMode != HVAC_OFF) {
            drawHvacAirflow(canvas, dx, dy, dw, dh, SystemClock.uptimeMillis());
        }

        // 7) Rear defogger lines
        if (rearDefog) {
            strokePaint.setStrokeWidth(Math.max(1.4f, dw * 0.008f));
            strokePaint.setColor(0xBBFB923C);
            for (int r = 0; r < 3; r++) {
                float ry = dy + dh * (0.865f + r * 0.025f);
                canvas.drawLine(dx + dw * 0.28f, ry, dx + dw * 0.72f, ry, strokePaint);
            }
        }

        // 8) Headlamp & charging port indicators
        if (lowOn) {
            glowPaint.setColor(highBeam ? 0x6038BDF8 : 0x4CFEF08A);
            canvas.drawCircle(lampLX, lampY, lampR * 1.45f, glowPaint);
            canvas.drawCircle(lampRX, lampY, lampR * 1.45f, glowPaint);
            fillPaint.setColor(highBeam ? 0xFFE0F2FE : 0xFFFEF9C3);
            canvas.drawCircle(lampLX, lampY, lampR * 0.82f, fillPaint);
            canvas.drawCircle(lampRX, lampY, lampR * 0.82f, fillPaint);
        }
        if (charging) {
            glowPaint.setColor(0x6622C55E);
            tmpRect.set(dx + dw * 0.38f, dy + dh * 0.006f, dx + dw * 0.62f, dy + dh * 0.042f);
            canvas.drawRoundRect(tmpRect, 6f, 6f, glowPaint);
            fillPaint.setColor(0xFF22C55E);
            tmpRect.set(dx + dw * 0.415f, dy + dh * 0.013f, dx + dw * 0.585f, dy + dh * 0.032f);
            canvas.drawRoundRect(tmpRect, 4f, 4f, fillPaint);
        }

        // 9) Brake lights + HMSL
        if (brakeLight) {
            fillPaint.setColor(0xFFFF3B3B);
            tmpRect.set(dx + dw * 0.355f, dy + dh * 0.795f, dx + dw * 0.645f, dy + dh * 0.809f);
            canvas.drawRoundRect(tmpRect, 4f, 4f, fillPaint);
            tmpRect.set(dx + dw * 0.18f, dy + dh * 0.955f, dx + dw * 0.35f, dy + dh * 0.977f);
            canvas.drawRoundRect(tmpRect, 4f, 4f, fillPaint);
            tmpRect.set(dx + dw * 0.65f, dy + dh * 0.955f, dx + dw * 0.82f, dy + dh * 0.977f);
            canvas.drawRoundRect(tmpRect, 4f, 4f, fillPaint);
        }

        // 10) Individual 4-door open/closed bars + open door highlight
        float indW = Math.max(3.5f, dw * 0.026f);
        float lx = dx + dw * 0.035f;
        float rx = dx + dw * 0.965f - indW;
        float[][] doorRects = {
            {lx, dy + dh * 0.36f, lx + indW, dy + dh * 0.53f}, // FL
            {rx, dy + dh * 0.36f, rx + indW, dy + dh * 0.53f}, // FR
            {lx, dy + dh * 0.56f, lx + indW, dy + dh * 0.73f}, // RL
            {rx, dy + dh * 0.56f, rx + indW, dy + dh * 0.73f}  // RR
        };
        for (int di = 0; di < 4; di++) {
            boolean open = this.c != null && di < this.c.length && this.c[di];
            fillPaint.setColor(open ? 0xFFF97316 : 0xCC22C55E);
            tmpRect.set(doorRects[di][0], doorRects[di][1], doorRects[di][2], doorRects[di][3]);
            canvas.drawRoundRect(tmpRect, indW, indW, fillPaint);
            if (open) {
                glowPaint.setColor(0x55F97316);
                tmpRect.inset(-indW * 0.8f, -indW * 0.5f);
                canvas.drawRoundRect(tmpRect, indW * 1.4f, indW * 1.4f, glowPaint);
            }
        }

        // 11) Trunk open indicator
        if (this.d) {
            fillPaint.setColor(0xCCF97316);
            tmpRect.set(dx + dw * 0.25f, dy + dh * 0.965f, dx + dw * 0.75f, dy + dh * 1.005f);
            canvas.drawRoundRect(tmpRect, 4f, 4f, fillPaint);
        }

        // 12) Open front windows & sunroof highlights
        if (this.f) {
            fillPaint.setColor(0xBBFACC15);
            tmpRect.set(dx + dw * 0.09f, dy + dh * 0.37f, dx + dw * 0.145f, dy + dh * 0.52f);
            canvas.drawRoundRect(tmpRect, 3f, 3f, fillPaint);
        }
        if (this.g) {
            fillPaint.setColor(0xBBFACC15);
            tmpRect.set(dx + dw * 0.855f, dy + dh * 0.37f, dx + dw * 0.91f, dy + dh * 0.52f);
            canvas.drawRoundRect(tmpRect, 3f, 3f, fillPaint);
        }
        if (this.h) {
            strokePaint.setStrokeWidth(Math.max(1.8f, dw * 0.012f));
            strokePaint.setColor(0xEEFACC15);
            tmpRect.set(dx + dw * 0.30f, dy + dh * 0.43f, dx + dw * 0.70f, dy + dh * 0.62f);
            canvas.drawRoundRect(tmpRect, 6f, 6f, strokePaint);
        }

        // 13) TPMS warning wheels (highlight red only when warning > 0)
        if (this.i != null && this.i.length >= 4) {
            float tw = Math.max(4f, dw * 0.045f);
            float th = dh * 0.11f;
            float[][] wheelPos = {
                {dx - tw * 0.3f, dy + dh * 0.18f},
                {dx + dw - tw * 0.7f, dy + dh * 0.18f},
                {dx - tw * 0.3f, dy + dh * 0.71f},
                {dx + dw - tw * 0.7f, dy + dh * 0.71f}
            };
            for (int wi = 0; wi < 4; wi++) {
                if (this.i[wi] > 0) {
                    fillPaint.setColor(0xEEEF4444);
                    tmpRect.set(wheelPos[wi][0], wheelPos[wi][1], wheelPos[wi][0] + tw, wheelPos[wi][1] + th);
                    canvas.drawRoundRect(tmpRect, tw * 0.4f, tw * 0.4f, fillPaint);
                }
            }
        }

        // Animate airflow ONLY while visible on screen (0% CPU when hidden)
        if (isShown() && hvacMode != HVAC_OFF) {
            postInvalidateDelayed(120L);
        }
    }

    private void drawSeatZone(Canvas canvas, float cx, float cy, float sw, float sh, int heatLvl, int ventLvl) {
        int lvl = heatLvl > 0 ? heatLvl : ventLvl;
        boolean isHeat = heatLvl > 0;
        tmpRect.set(cx - sw * 0.5f, cy - sh * 0.5f, cx + sw * 0.5f, cy + sh * 0.5f);
        float rad = sw * 0.26f;

        if (lvl <= 0) {
            strokePaint.setStrokeWidth(1.1f);
            strokePaint.setColor(0x2A94A3B8);
            canvas.drawRoundRect(tmpRect, rad, rad, strokePaint);
            return;
        }

        int baseRgb = isHeat ? 0x00F97316 : 0x0038BDF8;
        int fillAlpha = 48 + Math.min(3, lvl) * 32;
        fillPaint.setColor(baseRgb | (fillAlpha << 24));
        canvas.drawRoundRect(tmpRect, rad, rad, fillPaint);

        strokePaint.setStrokeWidth(Math.max(1.5f, sw * 0.045f));
        strokePaint.setColor(baseRgb | 0xDD000000);
        canvas.drawRoundRect(tmpRect, rad, rad, strokePaint);

        float dotY = cy + sh * 0.28f;
        float dotR = Math.max(1.8f, sw * 0.055f);
        float gap = sw * 0.18f;
        for (int idx = 0; idx < 3; idx++) {
            float px = cx + (idx - 1) * gap;
            fillPaint.setColor(idx < lvl ? (isHeat ? 0xFFFFDBA7 : 0xFFBAE6FD) : 0x4464748B);
            canvas.drawCircle(px, dotY, dotR, fillPaint);
        }
    }

    private void drawHvacAirflow(Canvas canvas, float dx, float dy, float dw, float dh, long now) {
        int mainColor = (hvacMode == HVAC_HEAT) ? 0xFFFF7A3D : (hvacMode == HVAC_COOL) ? 0xFF38BDF8 : 0xFF34D399;
        int glowColor = (hvacMode == HVAC_HEAT) ? 0x44F97316 : (hvacMode == HVAC_COOL) ? 0x440EA5E9 : 0x4410B981;

        float phase = (now % 1100L) / 1100f * (float) (Math.PI * 2.0);
        float startY = dy + dh * 0.292f;
        float lenY = dh * 0.125f;
        float amp = dw * 0.018f;

        int ventCount = hvacDriverOnly ? 2 : VENT_U.length;
        for (int vi = 0; vi < ventCount; vi++) {
            float vx = dx + dw * VENT_U[vi];
            glowPaint.setColor(glowColor);
            canvas.drawCircle(vx, startY, dw * 0.034f, glowPaint);

            for (int s = -1; s <= 1; s += 2) {
                float sx = vx + s * dw * 0.014f;
                wavePath.reset();
                for (int step = 0; step <= 8; step++) {
                    float t = step / 8f;
                    float py = startY + t * lenY;
                    float wave = (float) Math.sin(t * 5.2f - phase + s * 0.7f) * amp * (0.4f + 0.6f * t);
                    float px = sx + wave;
                    if (step == 0) wavePath.moveTo(px, py);
                    else wavePath.lineTo(px, py);
                }
                airPaint.setStrokeWidth(Math.max(2.4f, dw * 0.016f));
                airPaint.setColor(glowColor);
                canvas.drawPath(wavePath, airPaint);

                airPaint.setStrokeWidth(Math.max(1.3f, dw * 0.008f));
                airPaint.setColor((mainColor & 0x00FFFFFF) | (225 << 24));
                canvas.drawPath(wavePath, airPaint);
            }
        }
    }
}
