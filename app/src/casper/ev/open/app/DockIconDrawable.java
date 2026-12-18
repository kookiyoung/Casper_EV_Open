package casper.ev.open.app;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

/**
 * Crisp vector-drawn icons for the persistent left overlay dock.
 */
final class DockIconDrawable extends Drawable {

    static final int ICON_MAP = 0;
    static final int ICON_HOME = 1;
    static final int ICON_YOUTUBE = 2;
    static final int ICON_CLIMATE = 3;
    static final int ICON_VEHICLE = 4;

    private final int kind;
    private final int color;
    private final Paint strokePaint;
    private final Paint fillPaint;
    private final Path path = new Path();
    private final RectF rect = new RectF();

    DockIconDrawable(int kind, int color) {
        this.kind = kind;
        this.color = color;

        strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        strokePaint.setColor(color);
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeCap(Paint.Cap.ROUND);
        strokePaint.setStrokeJoin(Paint.Join.ROUND);

        fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        fillPaint.setColor(color);
        fillPaint.setStyle(Paint.Style.FILL);
    }

    @Override
    public void draw(Canvas canvas) {
        Rect b = getBounds();
        float w = b.width();
        float h = b.height();
        float s = Math.min(w, h);
        if (s <= 0f) return;

        float cx = b.left + w * 0.5f;
        float cy = b.top + h * 0.5f;
        float u = s / 24.0f; // 24x24 normalized grid
        float ox = cx - 12.0f * u;
        float oy = cy - 12.0f * u;

        strokePaint.setStrokeWidth(Math.max(1.5f, 1.9f * u));

        switch (kind) {
            case ICON_MAP:
                drawMapPin(canvas, ox, oy, u);
                break;
            case ICON_HOME:
                drawHome(canvas, ox, oy, u);
                break;
            case ICON_YOUTUBE:
                drawYouTube(canvas, ox, oy, u);
                break;
            case ICON_CLIMATE:
                drawClimateFan(canvas, cx, cy, u);
                break;
            case ICON_VEHICLE:
                drawVehicle(canvas, ox, oy, u);
                break;
            default:
                break;
        }
    }

    private void drawMapPin(Canvas canvas, float ox, float oy, float u) {
        path.reset();
        path.moveTo(ox + 12f * u, oy + 21f * u);
        path.cubicTo(ox + 12f * u, oy + 21f * u, ox + 18.5f * u, oy + 14.5f * u, ox + 18.5f * u, oy + 9.5f * u);
        path.cubicTo(ox + 18.5f * u, oy + 5.9f * u, ox + 15.6f * u, oy + 3f * u, ox + 12f * u, oy + 3f * u);
        path.cubicTo(ox + 8.4f * u, oy + 3f * u, ox + 5.5f * u, oy + 5.9f * u, ox + 5.5f * u, oy + 9.5f * u);
        path.cubicTo(ox + 5.5f * u, oy + 14.5f * u, ox + 12f * u, oy + 21f * u, ox + 12f * u, oy + 21f * u);
        path.close();
        canvas.drawPath(path, strokePaint);
        canvas.drawCircle(ox + 12f * u, oy + 9.5f * u, 2.3f * u, fillPaint);
    }

    private void drawHome(Canvas canvas, float ox, float oy, float u) {
        // Roof
        path.reset();
        path.moveTo(ox + 3.2f * u, oy + 11.2f * u);
        path.lineTo(ox + 12f * u, oy + 4.0f * u);
        path.lineTo(ox + 20.8f * u, oy + 11.2f * u);
        canvas.drawPath(path, strokePaint);

        // House body & doorway
        path.reset();
        path.moveTo(ox + 5.8f * u, oy + 9.4f * u);
        path.lineTo(ox + 5.8f * u, oy + 19.6f * u);
        path.lineTo(ox + 10.0f * u, oy + 19.6f * u);
        path.lineTo(ox + 10.0f * u, oy + 14.0f * u);
        path.lineTo(ox + 14.0f * u, oy + 14.0f * u);
        path.lineTo(ox + 14.0f * u, oy + 19.6f * u);
        path.lineTo(ox + 18.2f * u, oy + 19.6f * u);
        path.lineTo(ox + 18.2f * u, oy + 9.4f * u);
        canvas.drawPath(path, strokePaint);
    }

    private void drawYouTube(Canvas canvas, float ox, float oy, float u) {
        rect.set(ox + 2.5f * u, oy + 5f * u, ox + 21.5f * u, oy + 19f * u);
        canvas.drawRoundRect(rect, 4.2f * u, 4.2f * u, strokePaint);

        path.reset();
        path.moveTo(ox + 10f * u, oy + 8.8f * u);
        path.lineTo(ox + 16f * u, oy + 12f * u);
        path.lineTo(ox + 10f * u, oy + 15.2f * u);
        path.close();
        canvas.drawPath(path, fillPaint);
    }

    private void drawClimateFan(Canvas canvas, float cx, float cy, float u) {
        canvas.drawCircle(cx, cy, 2.0f * u, fillPaint);
        for (int i = 0; i < 3; i++) {
            canvas.save();
            canvas.rotate(i * 120f, cx, cy);
            path.reset();
            path.moveTo(cx, cy - 2.0f * u);
            path.cubicTo(cx - 3.8f * u, cy - 5.2f * u, cx - 2.2f * u, cy - 9.6f * u, cx + 1.4f * u, cy - 9.2f * u);
            path.cubicTo(cx + 4.2f * u, cy - 8.8f * u, cx + 3.4f * u, cy - 4.0f * u, cx + 1.4f * u, cy - 1.6f * u);
            canvas.drawPath(path, strokePaint);
            canvas.restore();
        }
    }

    private void drawVehicle(Canvas canvas, float ox, float oy, float u) {
        path.reset();
        path.moveTo(ox + 4.2f * u, oy + 14f * u);
        path.lineTo(ox + 6.0f * u, oy + 8.2f * u);
        path.lineTo(ox + 16.5f * u, oy + 8.2f * u);
        path.lineTo(ox + 19.2f * u, oy + 11.6f * u);
        path.lineTo(ox + 20.8f * u, oy + 12.2f * u);
        path.lineTo(ox + 20.8f * u, oy + 15.8f * u);
        path.lineTo(ox + 3.2f * u, oy + 15.8f * u);
        path.lineTo(ox + 3.2f * u, oy + 14f * u);
        path.close();
        canvas.drawPath(path, strokePaint);

        canvas.drawCircle(ox + 7.2f * u, oy + 16.5f * u, 2.1f * u, fillPaint);
        canvas.drawCircle(ox + 16.8f * u, oy + 16.5f * u, 2.1f * u, fillPaint);
    }

    @Override
    public void setAlpha(int alpha) {
        strokePaint.setAlpha(alpha);
        fillPaint.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        strokePaint.setColorFilter(colorFilter);
        fillPaint.setColorFilter(colorFilter);
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
