package casper.ev.open.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.view.View;

/**
 * 이번 주행 실시간 속도 추이 곡선 그래프 (CasperEV Open 포팅, KitKat Dalvik 60fps 무할당 캐싱).
 */
final class SpeedGraphView extends View {
    private static final int[] REFS_COMPACT = {0, 50, 80};
    private static final int[] REFS_FULL = {0, 50, 80, 100};

    private int[] samples = new int[0];
    private boolean compact = false;
    private int dataVersion = 0;

    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path linePath = new Path();
    private final Path areaPath = new Path();

    private int cachedW = -1, cachedH = -1, cachedDataVer = -1, cachedAccent = 0;
    private float dp, padL, padR, padT, padB, gw, gh;
    private int maxSpd, yMax;
    private float lastX, lastY, peakX, peakY;
    private boolean hasCurve;

    SpeedGraphView(Context ctx) {
        super(ctx);
        dp = ctx.getResources().getDisplayMetrics().density;
        gridPaint.setStyle(Paint.Style.STROKE);
        gridPaint.setColor(0x28FFFFFF);
        gridPaint.setStrokeWidth(1f * dp);
        labelPaint.setTypeface(Typeface.DEFAULT_BOLD);
        fillPaint.setStyle(Paint.Style.FILL);
        glowPaint.setStyle(Paint.Style.STROKE);
        glowPaint.setStrokeCap(Paint.Cap.ROUND);
        glowPaint.setStrokeJoin(Paint.Join.ROUND);
        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeCap(Paint.Cap.ROUND);
        linePaint.setStrokeJoin(Paint.Join.ROUND);
        dotPaint.setStyle(Paint.Style.FILL);
    }

    void setData(int[] speedSamples, boolean compactMode) {
        this.samples = (speedSamples != null) ? speedSamples : new int[0];
        this.compact = compactMode;
        this.dataVersion++;
        if (isShown()) {
            invalidate();
        }
    }

    private void rebuildCache(int w, int h) {
        int accent = VehicleActivity.m7;
        if (w == cachedW && h == cachedH && dataVersion == cachedDataVer && accent == cachedAccent) {
            return;
        }
        cachedW = w;
        cachedH = h;
        cachedDataVer = dataVersion;
        cachedAccent = accent;

        padL = compact ? 6f * dp : 32f * dp;
        padR = 8f * dp;
        padT = compact ? 6f * dp : 14f * dp;
        padB = compact ? 6f * dp : 14f * dp;
        gw = Math.max(1f, w - padL - padR);
        gh = Math.max(1f, h - padT - padB);

        maxSpd = 0;
        int peakIdx = 0;
        for (int i = 0; i < samples.length; i++) {
            if (samples[i] >= maxSpd) {
                maxSpd = samples[i];
                peakIdx = i;
            }
        }
        yMax = Math.max(100, ((maxSpd + 19) / 20) * 20);
        if (yMax > 200) yMax = 200;

        int rgb = accent & 0x00FFFFFF;
        fillPaint.setShader(new LinearGradient(0f, padT, 0f, padT + gh, rgb | 0x55000000, 0x00000000, Shader.TileMode.CLAMP));
        glowPaint.setColor(rgb | 0x44000000);
        glowPaint.setStrokeWidth((compact ? 4.2f : 6.0f) * dp);
        linePaint.setColor(rgb | 0xFF000000);
        linePaint.setStrokeWidth((compact ? 1.8f : 2.3f) * dp);

        linePath.reset();
        areaPath.reset();
        hasCurve = samples.length >= 2;
        if (!hasCurve) return;

        float stepX = gw / (samples.length - 1);
        float prevX = padL;
        float prevY = padT + gh * (1f - Math.min(1f, Math.max(0, samples[0]) / (float) yMax));
        linePath.moveTo(prevX, prevY);
        areaPath.moveTo(prevX, padT + gh);
        areaPath.lineTo(prevX, prevY);

        lastX = prevX;
        lastY = prevY;
        peakX = prevX;
        peakY = prevY;

        for (int i = 1; i < samples.length; i++) {
            float x = padL + stepX * i;
            float y = padT + gh * (1f - Math.min(1f, Math.max(0, samples[i]) / (float) yMax));
            float midX = (prevX + x) * 0.5f;
            float midY = (prevY + y) * 0.5f;
            linePath.quadTo(prevX, prevY, midX, midY);
            areaPath.quadTo(prevX, prevY, midX, midY);
            prevX = x;
            prevY = y;
            lastX = x;
            lastY = y;
            if (i == peakIdx) {
                peakX = x;
                peakY = y;
            }
        }
        linePath.lineTo(lastX, lastY);
        areaPath.lineTo(lastX, lastY);
        areaPath.lineTo(lastX, padT + gh);
        areaPath.close();
    }

    @Override
    protected void onDraw(Canvas c) {
        int w = getWidth();
        int h = getHeight();
        if (w <= 16 || h <= 16) return;

        rebuildCache(w, h);

        labelPaint.setColor(VehicleActivity.g7);
        labelPaint.setTextSize(9.5f * dp);
        labelPaint.setTextAlign(Paint.Align.RIGHT);

        int[] refs = compact ? REFS_COMPACT : REFS_FULL;
        for (int i = 0; i < refs.length; i++) {
            int rv = (!compact && i == refs.length - 1) ? yMax : refs[i];
            if (rv > yMax) continue;
            float ry = padT + gh * (1f - rv / (float) yMax);
            c.drawLine(padL, ry, padL + gw, ry, gridPaint);
            if (!compact) {
                c.drawText(String.valueOf(rv), padL - 5f * dp, ry + 3.5f * dp, labelPaint);
            }
        }

        if (!hasCurve) {
            labelPaint.setTextAlign(Paint.Align.CENTER);
            labelPaint.setTextSize((compact ? 11f : 12.5f) * dp);
            c.drawText("주행 시작 시 속도 그래프가 기록됩니다", w * 0.5f, h * 0.54f, labelPaint);
            return;
        }

        c.drawPath(areaPath, fillPaint);
        c.drawPath(linePath, glowPaint);
        c.drawPath(linePath, linePaint);

        // Peak marker
        if (maxSpd > 0) {
            dotPaint.setColor(0xFFF59E0B);
            c.drawCircle(peakX, peakY, (compact ? 2.6f : 3.6f) * dp, dotPaint);
            if (!compact) {
                labelPaint.setColor(0xFFFBBF24);
                labelPaint.setTextAlign(Paint.Align.CENTER);
                labelPaint.setTextSize(10f * dp);
                c.drawText("최고 " + maxSpd + " km/h", Math.max(padL + 34f * dp, Math.min(w - 38f * dp, peakX)), Math.max(padT + 10f * dp, peakY - 6f * dp), labelPaint);
            }
        }

        // Latest point dot
        dotPaint.setColor(VehicleActivity.m7);
        c.drawCircle(lastX, lastY, (compact ? 3.0f : 4.0f) * dp, dotPaint);
    }
}
