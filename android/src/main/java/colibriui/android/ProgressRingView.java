package colibriui.android;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/** Anillo de progreso circular dibujado a mano: track gris + arco indigo con extremos redondeados. */
final class ProgressRingView extends View {
    private final float progress;
    private final int colorArgb;
    private final int trackArgb;

    ProgressRingView(Context ctx, float progress, int colorArgb, int trackArgb) {
        super(ctx);
        this.progress = Math.max(0f, Math.min(1f, progress));
        this.colorArgb = colorArgb;
        this.trackArgb = trackArgb;
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        // Siempre cuadrado al tamaño mínimo pedido (p. ej. 120dp), sin importar
        // lo que impongan los padres con WRAP/MATCH: un anillo no puede ser elipse.
        int size = Math.max(getSuggestedMinimumWidth(), getSuggestedMinimumHeight());
        int w = resolveSize(size, widthSpec);
        int h = resolveSize(size, heightSpec);
        setMeasuredDimension(w, h);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float density = getResources().getDisplayMetrics().density;
        float stroke = 8 * density;
        float inset = stroke / 2 + 2 * density;
        RectF rect = new RectF(inset, inset, getWidth() - inset, getHeight() - inset);

        Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
        track.setStyle(Paint.Style.STROKE);
        track.setStrokeWidth(stroke);
        track.setStrokeCap(Paint.Cap.ROUND);
        track.setColor(trackArgb);
        canvas.drawArc(rect, -90, 360, false, track);

        if (progress > 0f) {
            Paint arc = new Paint(Paint.ANTI_ALIAS_FLAG);
            arc.setStyle(Paint.Style.STROKE);
            arc.setStrokeWidth(stroke);
            arc.setStrokeCap(Paint.Cap.ROUND);
            arc.setColor(colorArgb);
            canvas.drawArc(rect, -90, 360 * progress, false, arc);
        }
    }
}
