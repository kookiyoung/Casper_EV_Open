package casper.ev.open.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.view.View;

/**
 * Smooth frequency-response curve preview for the 10-band EQ tab.
 * Pure Canvas (Android 4.4.2 / API 19 compatible, zero allocations during onDraw).
 */
final class EqCurveView extends View {

    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint zeroPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint curvePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path linePath = new Path();
    private final Path fillPath = new Path();

    private final float[] bandsDb = new float[EqAudioManager.BAND_COUNT];
    private boolean active = false;
    private float preampDb = 0f;
    private float density = 1f;

    EqCurveView(Context ctx) {
        super(ctx);
        density = ctx.getResources().getDisplayMetrics().density;
        gridPaint.setColor(0x2894A3B8);
        gridPaint.setStrokeWidth(Math.max(1f, density));
        zeroPaint.setColor(0x66CBD5E1);
        zeroPaint.setStrokeWidth(Math.max(1.2f, density));
        curvePaint.setStyle(Paint.Style.STROKE);
        curvePaint.setStrokeWidth(Math.max(2.6f, 2.8f * density));
        curvePaint.setStrokeCap(Paint.Cap.ROUND);
        curvePaint.setStrokeJoin(Paint.Join.ROUND);
        fillPaint.setStyle(Paint.Style.FILL);
        dotPaint.setStyle(Paint.Style.FILL);
        textPaint.setColor(0xFF94A3B8);
        textPaint.setTextSize(10.5f * density);
    }

    void setCurve(float[] values, boolean isActive, float effectivePreampDb) {
        if (values != null) {
            System.arraycopy(values, 0, bandsDb, 0, Math.min(values.length, bandsDb.length));
        }
        this.active = isActive;
        this.preampDb = effectivePreampDb;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        if (w <= 20f || h <= 20f) {
            return;
        }
        float padL = 32f * density;
        float padR = 14f * density;
        float padT = 12f * density;
        float padB = 20f * density;
        float gw = w - padL - padR;
        float gh = h - padT - padB;
        float midY = padT + gh * 0.5f;

        // Horizontal dB grid (+12, +6, 0, -6, -12)
        int[] dbLines = {12, 6, 0, -6, -12};
        textPaint.setTextAlign(Paint.Align.RIGHT);
        for (int db : dbLines) {
            float y = padT + gh * (0.5f - (db / 24.0f));
            canvas.drawLine(padL, y, padL + gw, y, db == 0 ? zeroPaint : gridPaint);
            canvas.drawText((db > 0 ? "+" : "") + db, padL - 6f * density, y + 3.5f * density, textPaint);
        }

        // Compute band coordinates
        float[] xs = new float[EqAudioManager.BAND_COUNT];
        float[] ys = new float[EqAudioManager.BAND_COUNT];
        textPaint.setTextAlign(Paint.Align.CENTER);
        for (int i = 0; i < EqAudioManager.BAND_COUNT; i++) {
            xs[i] = padL + gw * (i / (float) (EqAudioManager.BAND_COUNT - 1));
            float val = active ? bandsDb[i] : 0f;
            ys[i] = padT + gh * (0.5f - (val / 24.0f));
            canvas.drawLine(xs[i], padT, xs[i], padT + gh, gridPaint);
            canvas.drawText(EqAudioManager.BAND_LABELS[i], xs[i], h - 4f * density, textPaint);
        }

        // Smooth cubic path through band points
        linePath.reset();
        fillPath.reset();
        linePath.moveTo(xs[0], ys[0]);
        fillPath.moveTo(xs[0], midY);
        fillPath.lineTo(xs[0], ys[0]);
        for (int i = 0; i < EqAudioManager.BAND_COUNT - 1; i++) {
            float cx = (xs[i] + xs[i + 1]) * 0.5f;
            linePath.cubicTo(cx, ys[i], cx, ys[i + 1], xs[i + 1], ys[i + 1]);
            fillPath.cubicTo(cx, ys[i], cx, ys[i + 1], xs[i + 1], ys[i + 1]);
        }
        fillPath.lineTo(xs[EqAudioManager.BAND_COUNT - 1], midY);
        fillPath.close();

        int accent = active ? 0xFF38BDF8 : 0xFF64748B;
        int fillTop = active ? 0x4438BDF8 : 0x1A64748B;
        fillPaint.setShader(new LinearGradient(0f, padT, 0f, padT + gh, fillTop, 0x05000000, Shader.TileMode.CLAMP));
        canvas.drawPath(fillPath, fillPaint);
        fillPaint.setShader(null);

        curvePaint.setColor(accent);
        canvas.drawPath(linePath, curvePaint);

        dotPaint.setColor(active ? 0xFFE0F2FE : 0xFF94A3B8);
        float r = 3.5f * density;
        for (int i = 0; i < EqAudioManager.BAND_COUNT; i++) {
            canvas.drawCircle(xs[i], ys[i], r, dotPaint);
        }

        // Preamp headroom marker line (subtle amber)
        if (active && Math.abs(preampDb) > 0.1f) {
            float py = padT + gh * (0.5f - (preampDb / 24.0f));
            gridPaint.setColor(0x88FBBF24);
            canvas.drawLine(padL, py, padL + gw, py, gridPaint);
            gridPaint.setColor(0x2894A3B8);
        }
    }
}
