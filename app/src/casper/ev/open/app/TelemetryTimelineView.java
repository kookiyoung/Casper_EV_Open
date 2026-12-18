package casper.ev.open.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Synchronized 3-pane blackbox telemetry timeline view (API 19 compatible).
 * Pane 1: Speed (km/h)
 * Pane 2: Accelerator Pedal (%) & Brake (bar)
 * Pane 3: Longitudinal G-Force (G) with Accel/Decel Peak highlights
 */
final class TelemetryTimelineView extends View {

    interface OnViewStateListener {
        void onViewChanged(float startSec, float endSec, float zoom);
        void onCursorChanged(int sampleIdx, float timeSec, float spd, float pedal, float brake, float longg);
    }

    private DrivingLogStore.TelemetrySeries series;
    private float gThreshold = 0.40f;
    private float viewStartSec = 0.0f;
    private float viewSpanSec = 10.0f;
    private int cursorIdx = -1;
    private OnViewStateListener listener;

    private final float density;
    private final ScaleGestureDetector scaleDetector;
    private float lastTouchX;
    private float downX;
    private float downY;
    private boolean isDragging;
    private boolean wasScaling;

    private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dashPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint titlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint cursorPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint peakPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint peakTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Path linePath = new Path();
    private final Path fillPath = new Path();
    private final Path linePath2 = new Path();
    private final RectF paneRect = new RectF();
    private LinearGradient cachedSpdGrad;
    private float cachedSpdTop = -1f;
    private float cachedSpdBot = -1f;

    private static final ThreadLocal<SimpleDateFormat> FMT_WITH_DATE = new ThreadLocal<SimpleDateFormat>() {
        @Override
        protected SimpleDateFormat initialValue() {
            return new SimpleDateFormat("MM-dd HH:mm:ss", Locale.KOREA);
        }
    };
    private static final ThreadLocal<SimpleDateFormat> FMT_TIME_ONLY = new ThreadLocal<SimpleDateFormat>() {
        @Override
        protected SimpleDateFormat initialValue() {
            return new SimpleDateFormat("HH:mm:ss", Locale.KOREA);
        }
    };

    TelemetryTimelineView(Context ctx) {
        super(ctx);
        this.density = ctx.getResources().getDisplayMetrics().density;

        bgPaint.setColor(0x660B1220);
        borderPaint.setColor(0x4438BDF8);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(dp(1.0f));

        gridPaint.setColor(0x28FFFFFF);
        gridPaint.setStrokeWidth(dp(1.0f));

        dashPaint.setColor(0x88F59E0B);
        dashPaint.setStyle(Paint.Style.STROKE);
        dashPaint.setStrokeWidth(dp(1.0f));
        dashPaint.setPathEffect(new DashPathEffect(new float[]{dp(5.0f), dp(4.0f)}, 0));

        labelPaint.setColor(0xFFB0C4DE);
        labelPaint.setTextSize(sp(10.5f));

        titlePaint.setColor(0xFFE2E8F0);
        titlePaint.setTextSize(sp(11.5f));
        titlePaint.setFakeBoldText(true);

        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeWidth(dp(2.0f));
        linePaint.setStrokeJoin(Paint.Join.ROUND);
        linePaint.setStrokeCap(Paint.Cap.ROUND);

        fillPaint.setStyle(Paint.Style.FILL);

        cursorPaint.setColor(0xDDFFFFFF);
        cursorPaint.setStrokeWidth(dp(1.4f));

        peakPaint.setStyle(Paint.Style.FILL);
        peakTextPaint.setTextSize(sp(10.0f));
        peakTextPaint.setFakeBoldText(true);

        scaleDetector = new ScaleGestureDetector(ctx, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
            @Override
            public boolean onScaleBegin(ScaleGestureDetector detector) {
                wasScaling = true;
                return true;
            }

            @Override
            public boolean onScale(ScaleGestureDetector detector) {
                if (series == null || series.count < 2) return false;
                float factor = detector.getScaleFactor();
                float plotLeft = dp(44.0f);
                float plotWidth = Math.max(1.0f, getWidth() - plotLeft - dp(12.0f));
                float anchorRatio = Math.max(0.0f, Math.min(1.0f, (detector.getFocusX() - plotLeft) / plotWidth));
                zoomAround(factor, anchorRatio);
                return true;
            }
        });
    }

    private float dp(float v) {
        return v * density;
    }

    private float sp(float v) {
        return v * getResources().getDisplayMetrics().scaledDensity;
    }

    void setData(DrivingLogStore.TelemetrySeries s, float thresholdG, OnViewStateListener l) {
        this.series = s;
        this.gThreshold = Math.max(0.15f, thresholdG);
        this.listener = l;
        this.viewStartSec = 0.0f;
        this.viewSpanSec = (s != null && s.totalSec > 1.0f) ? s.totalSec : 10.0f;
        this.cursorIdx = -1;
        notifyViewChanged();
        invalidate();
    }

    void zoomBy(float factor) {
        zoomAround(factor, 0.5f);
    }

    void resetZoom() {
        if (series == null || series.count < 2) return;
        viewStartSec = 0.0f;
        viewSpanSec = series.totalSec;
        notifyViewChanged();
        invalidate();
    }

    void focusTime(float centerSec, float windowSec) {
        if (series == null || series.count < 2) return;
        float total = series.totalSec;
        float span = Math.max(Math.min(total, 6.0f), Math.min(total, windowSec));
        float start = Math.max(0.0f, Math.min(total - span, centerSec - (span * 0.5f)));
        viewSpanSec = span;
        viewStartSec = start;
        cursorIdx = findNearestIndex(centerSec);
        notifyViewChanged();
        notifyCursor();
        invalidate();
    }

    private void zoomAround(float factor, float anchorRatio) {
        if (series == null || series.count < 2 || factor <= 0.0f) return;
        float total = series.totalSec;
        float minSpan = Math.min(total, 5.0f);
        float newSpan = Math.max(minSpan, Math.min(total, viewSpanSec / factor));
        float anchorSec = viewStartSec + (viewSpanSec * anchorRatio);
        float newStart = anchorSec - (newSpan * anchorRatio);
        newStart = Math.max(0.0f, Math.min(total - newSpan, newStart));
        viewSpanSec = newSpan;
        viewStartSec = newStart;
        notifyViewChanged();
        invalidate();
    }

    private void notifyViewChanged() {
        if (listener != null && series != null && series.totalSec > 0.0f) {
            float zoom = series.totalSec / Math.max(1.0f, viewSpanSec);
            listener.onViewChanged(viewStartSec, viewStartSec + viewSpanSec, zoom);
        }
    }

    private void notifyCursor() {
        if (listener != null && series != null && cursorIdx >= 0 && cursorIdx < series.count) {
            listener.onCursorChanged(
                    cursorIdx,
                    series.relSec[cursorIdx],
                    series.spd[cursorIdx],
                    series.pedal[cursorIdx],
                    series.brake[cursorIdx],
                    series.longg[cursorIdx]
            );
        }
    }

    private int findNearestIndex(float targetSec) {
        if (series == null || series.count == 0) return -1;
        int lo = 0;
        int hi = series.count - 1;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (series.relSec[mid] < targetSec) lo = mid + 1;
            else hi = mid;
        }
        if (lo > 0 && Math.abs(series.relSec[lo - 1] - targetSec) < Math.abs(series.relSec[lo] - targetSec)) {
            return lo - 1;
        }
        return lo;
    }

    static String formatSec(float sec) {
        int s = Math.max(0, Math.round(sec));
        int h = s / 3600;
        int m = (s % 3600) / 60;
        int r = s % 60;
        if (h > 0) {
            return String.format(Locale.US, "%d:%02d:%02d", h, m, r);
        }
        return String.format(Locale.US, "%02d:%02d", m, r);
    }

    static String formatTimeLabel(DrivingLogStore.TelemetrySeries s, float relSec, boolean withDate) {
        if (s != null && s.startEpochMs > 0L) {
            long ms = s.startEpochMs + Math.round(relSec * 1000.0f);
            SimpleDateFormat fmt = withDate ? FMT_WITH_DATE.get() : FMT_TIME_ONLY.get();
            return fmt.format(new Date(ms));
        }
        return formatSec(relSec);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (series == null || series.count < 2) {
            return super.onTouchEvent(event);
        }
        scaleDetector.onTouchEvent(event);
        float plotLeft = dp(44.0f);
        float plotWidth = Math.max(1.0f, getWidth() - plotLeft - dp(12.0f));

        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            downX = event.getX();
            downY = event.getY();
            lastTouchX = downX;
            isDragging = false;
            wasScaling = false;
            getParent().requestDisallowInterceptTouchEvent(true);
            return true;
        } else if (action == MotionEvent.ACTION_MOVE) {
            if (event.getPointerCount() == 1 && !wasScaling) {
                float dx = event.getX() - lastTouchX;
                if (!isDragging && Math.abs(event.getX() - downX) > dp(6.0f)) {
                    isDragging = true;
                }
                if (isDragging) {
                    if (viewSpanSec < series.totalSec - 0.05f) {
                        float secDelta = (-dx / plotWidth) * viewSpanSec;
                        viewStartSec = Math.max(0.0f, Math.min(series.totalSec - viewSpanSec, viewStartSec + secDelta));
                        notifyViewChanged();
                        invalidate();
                    } else {
                        // At 1x full view, dragging scrubs cursor smoothly
                        float ratio = Math.max(0.0f, Math.min(1.0f, (event.getX() - plotLeft) / plotWidth));
                        cursorIdx = findNearestIndex(viewStartSec + ratio * viewSpanSec);
                        notifyCursor();
                        invalidate();
                    }
                }
                lastTouchX = event.getX();
            }
            return true;
        } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            if (!isDragging && !wasScaling && event.getPointerCount() == 1) {
                float ratio = Math.max(0.0f, Math.min(1.0f, (event.getX() - plotLeft) / plotWidth));
                cursorIdx = findNearestIndex(viewStartSec + ratio * viewSpanSec);
                notifyCursor();
                invalidate();
            }
            isDragging = false;
            wasScaling = false;
            getParent().requestDisallowInterceptTouchEvent(false);
            return true;
        }
        return true;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        if (series == null || series.count < 2) {
            titlePaint.setColor(0xFF94A3B8);
            titlePaint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("표시할 텔레메트리 시계열 데이터가 없습니다.", w * 0.5f, h * 0.5f, titlePaint);
            titlePaint.setTextAlign(Paint.Align.LEFT);
            return;
        }

        float plotLeft = dp(44.0f);
        float plotRight = w - dp(12.0f);
        float plotWidth = Math.max(1.0f, plotRight - plotLeft);
        float gap = dp(7.0f);
        float axisH = dp(20.0f);
        float availH = Math.max(dp(120.0f), h - axisH - (gap * 2.0f));
        float h1 = availH * 0.31f;
        float h2 = availH * 0.31f;
        float h3 = availH - h1 - h2;

        float top1 = 0.0f;
        float top2 = top1 + h1 + gap;
        float top3 = top2 + h2 + gap;

        float viewEndSec = viewStartSec + viewSpanSec;
        int iStart = Math.max(0, findNearestIndex(viewStartSec) - 1);
        int iEnd = Math.min(series.count - 1, findNearestIndex(viewEndSec) + 1);

        // Compute dynamic speed max in visible window (min 60 km/h)
        float maxSpd = 60.0f;
        for (int i = iStart; i <= iEnd; i++) {
            if (series.spd[i] > maxSpd) maxSpd = series.spd[i];
        }
        maxSpd = (float) (Math.ceil(maxSpd / 20.0) * 20.0);

        // --- Pane 1: Speed (km/h) ---
        drawPaneFrame(canvas, plotLeft, top1, plotRight, top1 + h1, "속도 (km/h)",
                String.format(Locale.US, "%.0f", maxSpd), "0");
        float p1Top = top1 + dp(18.0f);
        float p1Bot = top1 + h1 - dp(6.0f);
        float p1H = Math.max(1.0f, p1Bot - p1Top);
        canvas.save();
        canvas.clipRect(plotLeft, top1, plotRight, top1 + h1);
        linePath.reset();
        fillPath.reset();
        boolean first = true;
        float firstX = plotLeft;
        float lastX = plotLeft;
        for (int i = iStart; i <= iEnd; i++) {
            float x = plotLeft + ((series.relSec[i] - viewStartSec) / viewSpanSec) * plotWidth;
            float y = p1Bot - (series.spd[i] / maxSpd) * p1H;
            if (first) {
                linePath.moveTo(x, y);
                fillPath.moveTo(x, p1Bot);
                fillPath.lineTo(x, y);
                firstX = x;
                first = false;
            } else {
                linePath.lineTo(x, y);
                fillPath.lineTo(x, y);
            }
            lastX = x;
        }
        fillPath.lineTo(lastX, p1Bot);
        fillPath.lineTo(firstX, p1Bot);
        fillPath.close();
        if (cachedSpdGrad == null || cachedSpdTop != p1Top || cachedSpdBot != p1Bot) {
            cachedSpdTop = p1Top;
            cachedSpdBot = p1Bot;
            cachedSpdGrad = new LinearGradient(0, p1Top, 0, p1Bot, 0x5538BDF8, 0x0538BDF8, Shader.TileMode.CLAMP);
        }
        fillPaint.setShader(cachedSpdGrad);
        canvas.drawPath(fillPath, fillPaint);
        linePaint.setColor(0xFF38BDF8);
        canvas.drawPath(linePath, linePaint);
        canvas.restore();

        // --- Pane 2: Accelerator Pedal (%) & Brake (bar) ---
        drawPaneFrame(canvas, plotLeft, top2, plotRight, top2 + h2, "", "100%", "0");
        titlePaint.setColor(0xFF34D399);
        canvas.drawText("가속 페달 (%)", plotLeft + dp(8.0f), top2 + dp(13.0f), titlePaint);
        titlePaint.setColor(0xFFFB7185);
        canvas.drawText(String.format(Locale.US, "브레이크 (0~%.0f bar)", series.maxBrake), plotLeft + dp(96.0f), top2 + dp(13.0f), titlePaint);
        float p2Top = top2 + dp(18.0f);
        float p2Bot = top2 + h2 - dp(6.0f);
        float p2H = Math.max(1.0f, p2Bot - p2Top);
        canvas.save();
        canvas.clipRect(plotLeft, top2, plotRight, top2 + h2);
        linePath.reset();
        linePath2.reset();
        first = true;
        for (int i = iStart; i <= iEnd; i++) {
            float x = plotLeft + ((series.relSec[i] - viewStartSec) / viewSpanSec) * plotWidth;
            float yPed = p2Bot - (series.pedal[i] / 100.0f) * p2H;
            float yBrk = p2Bot - Math.min(1.0f, series.brake[i] / Math.max(1.0f, series.maxBrake)) * p2H;
            if (first) {
                linePath.moveTo(x, yPed);
                linePath2.moveTo(x, yBrk);
                first = false;
            } else {
                linePath.lineTo(x, yPed);
                linePath2.lineTo(x, yBrk);
            }
        }
        linePaint.setColor(0xFF34D399);
        canvas.drawPath(linePath, linePaint);
        linePaint.setColor(0xFFFB7185);
        canvas.drawPath(linePath2, linePaint);
        canvas.restore();

        // --- Pane 3: Longitudinal G-Force (G) + Peaks ---
        float maxG = series.maxAbsG;
        drawPaneFrame(canvas, plotLeft, top3, plotRight, top3 + h3,
                String.format(Locale.US, "전후 가속도 (G · 기준 ±%.2fG)", gThreshold),
                String.format(Locale.US, "+%.2f", maxG),
                String.format(Locale.US, "-%.2f", maxG));
        float p3Top = top3 + dp(18.0f);
        float p3Bot = top3 + h3 - dp(8.0f);
        float p3Mid = (p3Top + p3Bot) * 0.5f;
        float p3Half = Math.max(1.0f, (p3Bot - p3Top) * 0.5f);

        // Zero line & threshold dashed lines
        canvas.drawLine(plotLeft, p3Mid, plotRight, p3Mid, gridPaint);
        if (gThreshold < maxG) {
            float yPosT = p3Mid - (gThreshold / maxG) * p3Half;
            float yNegT = p3Mid + (gThreshold / maxG) * p3Half;
            dashPaint.setColor(0x88F59E0B);
            canvas.drawLine(plotLeft, yPosT, plotRight, yPosT, dashPaint);
            dashPaint.setColor(0x88EF4444);
            canvas.drawLine(plotLeft, yNegT, plotRight, yNegT, dashPaint);
        }

        canvas.save();
        canvas.clipRect(plotLeft, top3, plotRight, top3 + h3);
        linePath.reset();
        first = true;
        for (int i = iStart; i <= iEnd; i++) {
            float x = plotLeft + ((series.relSec[i] - viewStartSec) / viewSpanSec) * plotWidth;
            float y = p3Mid - (series.longg[i] / maxG) * p3Half;
            if (first) {
                linePath.moveTo(x, y);
                first = false;
            } else {
                linePath.lineTo(x, y);
            }
        }
        linePaint.setColor(0xFFFBBF24);
        canvas.drawPath(linePath, linePaint);

        // Draw Accel/Decel Peak highlights
        for (DrivingLogStore.PeakEvent pe : series.peaks) {
            if (pe.timeSec < viewStartSec || pe.timeSec > viewEndSec) continue;
            float px = plotLeft + ((pe.timeSec - viewStartSec) / viewSpanSec) * plotWidth;
            float py = p3Mid - (pe.longg / maxG) * p3Half;
            int color = pe.isAccel ? (pe.overThreshold ? 0xFFF59E0B : 0xFF38BDF8)
                                   : (pe.overThreshold ? 0xFFEF4444 : 0xFFFB7185);
            peakPaint.setColor(0x44FFFFFF);
            canvas.drawCircle(px, py, dp(6.0f), peakPaint);
            peakPaint.setColor(color);
            canvas.drawCircle(px, py, dp(3.8f), peakPaint);

            String tag = String.format(Locale.US, "%s%+.2fG", pe.isAccel ? "▲" : "▼", pe.longg);
            peakTextPaint.setColor(color);
            float labelY = pe.isAccel ? Math.max(p3Top + dp(9.0f), py - dp(7.0f))
                                      : Math.min(p3Bot - dp(2.0f), py + dp(13.0f));
            float tw = peakTextPaint.measureText(tag);
            float labelX = Math.max(plotLeft + dp(2.0f), Math.min(plotRight - tw - dp(2.0f), px - tw * 0.5f));
            canvas.drawText(tag, labelX, labelY, peakTextPaint);
        }
        canvas.restore();

        // --- Cursor across all 3 panes ---
        if (cursorIdx >= 0 && cursorIdx < series.count) {
            float cSec = series.relSec[cursorIdx];
            if (cSec >= viewStartSec && cSec <= viewEndSec) {
                float cx = plotLeft + ((cSec - viewStartSec) / viewSpanSec) * plotWidth;
                canvas.drawLine(cx, top1, cx, top3 + h3, cursorPaint);
            }
        }

        // --- Shared X-Axis real date & time ticks ---
        float axisY = top3 + h3 + dp(14.0f);
        int ticks = 4;
        for (int t = 0; t <= ticks; t++) {
            float ratio = t / (float) ticks;
            float tx = plotLeft + ratio * plotWidth;
            float sec = viewStartSec + ratio * viewSpanSec;
            String lbl = formatTimeLabel(series, sec, true);
            labelPaint.setTextAlign(t == 0 ? Paint.Align.LEFT : (t == ticks ? Paint.Align.RIGHT : Paint.Align.CENTER));
            canvas.drawText(lbl, tx, axisY, labelPaint);
        }
        labelPaint.setTextAlign(Paint.Align.LEFT);
    }

    private void drawPaneFrame(Canvas c, float l, float t, float r, float b, String title, String topLbl, String botLbl) {
        paneRect.set(l, t, r, b);
        c.drawRoundRect(paneRect, dp(8.0f), dp(8.0f), bgPaint);
        c.drawRoundRect(paneRect, dp(8.0f), dp(8.0f), borderPaint);
        if (title != null && title.length() > 0) {
            titlePaint.setColor(0xFFE2E8F0);
            c.drawText(title, l + dp(8.0f), t + dp(13.0f), titlePaint);
        }
        labelPaint.setTextAlign(Paint.Align.RIGHT);
        c.drawText(topLbl, l - dp(5.0f), t + dp(14.0f), labelPaint);
        c.drawText(botLbl, l - dp(5.0f), b - dp(4.0f), labelPaint);
        labelPaint.setTextAlign(Paint.Align.LEFT);
    }
}
