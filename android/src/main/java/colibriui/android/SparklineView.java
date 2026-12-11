package colibriui.android;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.view.View;

import java.util.List;

/** Mini grafico de linea (Sparkline): linea del color dado + area bajo la curva con gradiente a transparente. */
final class SparklineView extends View {
    private final List<Double> values;
    private final int colorArgb;

    SparklineView(Context ctx, List<Double> values, int colorArgb) {
        super(ctx);
        this.values = values;
        this.colorArgb = colorArgb;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (values == null || values.size() < 2) return;
        float w = getWidth();
        float h = getHeight();
        double min = Double.POSITIVE_INFINITY, max = Double.NEGATIVE_INFINITY;
        for (double v : values) { min = Math.min(min, v); max = Math.max(max, v); }
        double range = (max - min) == 0 ? 1 : (max - min);
        float pad = 4f;

        Path line = new Path();
        Path fill = new Path();
        for (int i = 0; i < values.size(); i++) {
            float x = pad + (w - 2 * pad) * i / (values.size() - 1);
            float y = h - pad - (float) ((values.get(i) - min) / range) * (h - 2 * pad);
            if (i == 0) { line.moveTo(x, y); fill.moveTo(x, y); }
            else { line.lineTo(x, y); fill.lineTo(x, y); }
        }
        fill.lineTo(w - pad, h);
        fill.lineTo(pad, h);
        fill.close();

        Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        fillPaint.setShader(new LinearGradient(0, 0, 0, h,
            colorArgb, (colorArgb & 0x00FFFFFF),
            Shader.TileMode.CLAMP));
        canvas.drawPath(fill, fillPaint);

        Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        linePaint.setColor(colorArgb);
        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeWidth(2f * getResources().getDisplayMetrics().density);
        linePaint.setStrokeCap(Paint.Cap.ROUND);
        linePaint.setStrokeJoin(Paint.Join.ROUND);
        canvas.drawPath(line, linePaint);
    }
}
