package colibriui.android;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

/** Waveform de audio animada: barras vivas con fase continua (efecto de grabación). */
final class WaveformView extends View {
    private final int colorArgb;
    private ValueAnimator animator;
    private float phase;

    WaveformView(Context ctx, int colorArgb) {
        super(ctx);
        this.colorArgb = colorArgb;
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(1400);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.setRepeatMode(ValueAnimator.REVERSE);
        animator.addUpdateListener(a -> {
            phase = (Float) a.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (animator != null) animator.cancel();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth(), h = getHeight();
        if (w == 0 || h == 0) return;
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(colorArgb);
        paint.setStyle(Paint.Style.FILL);
        float barW = 5 * getResources().getDisplayMetrics().density;
        float gap = 3 * getResources().getDisplayMetrics().density;
        int count = Math.max(4, (int) (w / (barW + gap)));
        float totalW = count * (barW + gap) - gap;
        float x0 = (w - totalW) / 2f;
        for (int i = 0; i < count; i++) {
            double n = Math.abs(Math.sin(i * 1.7 + phase * 9.0) * 0.6
                    + Math.sin(i * 0.63 - phase * 5.0) * 0.4);
            float barH = (float) (h * (0.18 + 0.72 * Math.min(1, n)));
            float x = x0 + i * (barW + gap);
            canvas.drawRoundRect(x, (h - barH) / 2f, x + barW, (h + barH) / 2f, barW / 2f, barW / 2f, paint);
        }
    }
}
