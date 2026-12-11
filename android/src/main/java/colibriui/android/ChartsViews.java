package colibriui.android;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import java.util.List;

/** Grafico de barras con crecimiento escalonado animado al aparecer. */
final class BarChartView extends View {
    private final List<Double> values;
    private final int colorArgb;
    private float progress;

    BarChartView(Context ctx, List<Double> values, int colorArgb) {
        super(ctx);
        this.values = values;
        this.colorArgb = colorArgb;
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        ValueAnimator anim = ValueAnimator.ofFloat(0f, 1f);
        anim.setDuration(900);
        anim.setInterpolator(new DecelerateInterpolator());
        anim.addUpdateListener(a -> {
            progress = (Float) a.getAnimatedValue();
            invalidate();
        });
        post(anim::start);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (values.isEmpty()) return;
        double max = 0;
        for (double v : values) max = Math.max(max, v);
        if (max <= 0) max = 1;
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(colorArgb);
        float w = getWidth(), h = getHeight();
        float gap = w / (values.size() * 6f);
        float barW = w / values.size() - gap * 2;
        for (int i = 0; i < values.size(); i++) {
            float local = Math.max(0f, Math.min(1f, (progress - i * 0.07f) / 0.65f));
            float bh = (float) (values.get(i) / max * h * local);
            float x = gap + i * (barW + gap * 2);
            canvas.drawRoundRect(new RectF(x, h - bh, x + barW, h), barW * 0.32f, barW * 0.32f, paint);
        }
    }
}

/** Grafico circular (pie) cuyos segmentos crecen en secuencia al aparecer. */
final class PieChartView extends View {
    private final List<Double> values;
    private final List<Integer> colorsArgb;
    private float progress;

    PieChartView(Context ctx, List<Double> values, List<Integer> colorsArgb) {
        super(ctx);
        this.values = values;
        this.colorsArgb = colorsArgb;
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        // Cuadrado garantizado: sin esto, un padre WRAP (p. ej. Center) lo mide a 0.
        int size = Math.max(getSuggestedMinimumWidth(), getSuggestedMinimumHeight());
        setMeasuredDimension(resolveSize(size, widthSpec), resolveSize(size, heightSpec));
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        ValueAnimator anim = ValueAnimator.ofFloat(0f, 1f);
        anim.setDuration(900);
        anim.setInterpolator(new DecelerateInterpolator());
        anim.addUpdateListener(a -> {
            progress = (Float) a.getAnimatedValue();
            invalidate();
        });
        post(anim::start);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        double total = 0;
        for (double v : values) total += Math.max(0, v);
        if (total <= 0 || values.isEmpty()) return;
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setStyle(Paint.Style.FILL);
        float inset = 2 * getResources().getDisplayMetrics().density;
        RectF rect = new RectF(inset, inset, getWidth() - inset, getHeight() - inset);
        float start = -90f;
        float drawn = progress * 360f;
        float consumed = 0;
        for (int i = 0; i < values.size(); i++) {
            float seg = (float) (Math.max(0, values.get(i)) / total * 360);
            float segDrawn = Math.max(0, Math.min(seg, drawn - consumed));
            if (segDrawn > 0) {
                paint.setColor(colorsArgb.get(i % colorsArgb.size()));
                canvas.drawArc(rect, start, segDrawn, true, paint);
            }
            start += seg;
            consumed += seg;
        }
    }
}
