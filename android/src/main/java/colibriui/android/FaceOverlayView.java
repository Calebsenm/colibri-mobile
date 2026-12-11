package colibriui.android;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.view.View;

import java.util.List;

/**
 * Overlay de rostros detectados por Camera2 (STATISTICS_FACES).
 * Mapea las coordenadas del sensor a la vista aplicando la misma rotacion
 * que el preview (textureRotationDeg), escala de recorte central y espejo
 * si es camara frontal.
 */
final class FaceOverlayView extends View {
    private final CameraPreviewView camera;

    FaceOverlayView(Context ctx, CameraPreviewView camera) {
        super(ctx);
        this.camera = camera;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        List<Rect> faces = camera.faces();
        Rect active = camera.activeArray();
        float vw = getWidth(), vh = getHeight();
        if (faces.isEmpty() || active == null || vw == 0 || vh == 0) return;

        float rotDeg = camera.textureRotationDeg();
        boolean swapped = Math.abs(rotDeg % 180) == 90;
        float effW = swapped ? active.height() : active.width();
        float effH = swapped ? active.width() : active.height();
        float scale = Math.max(vw / effW, vh / effH);
        float acx = active.centerX(), acy = active.centerY();
        double rad = Math.toRadians(rotDeg);
        double cos = Math.cos(rad), sin = Math.sin(rad);
        boolean front = camera.isFrontCurrent();
        float density = getResources().getDisplayMetrics().density;

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(0xFF4CAF50);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2.5f * density);

        for (Rect r : faces) {
            float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE;
            float maxX = -Float.MAX_VALUE, maxY = -Float.MAX_VALUE;
            float[] xs = {r.left, r.right};
            float[] ys = {r.top, r.bottom};
            for (float px : xs) {
                for (float py : ys) {
                    float dx = px - acx, dy = py - acy;
                    float rx = (float) (acx + dx * cos - dy * sin);
                    float ry = (float) (acy + dx * sin + dy * cos);
                    float vx = (rx - acx) * scale + vw / 2f;
                    float vy = (ry - acy) * scale + vh / 2f;
                    if (front) vx = vw - vx;
                    minX = Math.min(minX, vx); maxX = Math.max(maxX, vx);
                    minY = Math.min(minY, vy); maxY = Math.max(maxY, vy);
                }
            }
            canvas.drawRoundRect(minX, minY, maxX, maxY, 14 * density, 14 * density, paint);
        }
    }
}
