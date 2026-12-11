package colibriui.android;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import colibriui.core.Glyph;

/** Partículas flotantes (corazones subiendo con sway, rotación y fade). Pool reciclado. */
final class ParticlesView extends View {
    private static final class Particle {
        float x, y, vx, vy, rot, vr, scale, life, maxLife;
    }

    private final int colorArgb;
    private final int count;
    private final List<Particle> particles = new ArrayList<>();
    private final Random random = new Random(42);
    private ValueAnimator animator;
    private long lastFrameNs;

    ParticlesView(Context ctx, int colorArgb, int count) {
        super(ctx);
        this.colorArgb = colorArgb;
        this.count = Math.max(1, Math.min(60, count));
    }

    private Particle spawn(float width, float height, boolean randomY) {
        Particle p = new Particle();
        respawn(p, width, height, randomY);
        return p;
    }

    private void respawn(Particle p, float width, float height, boolean randomY) {
        float density = getResources().getDisplayMetrics().density;
        p.x = random.nextFloat() * width;
        p.y = randomY ? random.nextFloat() * height : height + 24 * density;
        p.vy = -(42 + random.nextFloat() * 55) * density;
        p.vx = (random.nextFloat() - 0.5f) * 18 * density;
        p.rot = (random.nextFloat() - 0.5f) * 40;
        p.vr = (random.nextFloat() - 0.5f) * 60;
        p.scale = 0.7f + random.nextFloat() * 0.7f;
        p.life = 0;
        p.maxLife = 2.2f + random.nextFloat() * 1.6f;
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        // No limpiar: al reacoplar tras un rebuild las particulas siguen
        // donde iban (limpiar = reinicio visible en cada rebuild).
        lastFrameNs = System.nanoTime();
        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(Long.MAX_VALUE);
        animator.addUpdateListener(a -> {
            long now = System.nanoTime();
            float dt = Math.min(0.05f, (now - lastFrameNs) / 1e9f);
            lastFrameNs = now;
            float w = getWidth(), h = getHeight();
            if (w > 0 && h > 0) {
                while (particles.size() < count) particles.add(spawn(w, h, true));
                for (Particle p : particles) {
                    p.life += dt;
                    p.x += p.vx * dt + Math.sin(p.life * 3f + p.rot) * 12 * dt;
                    p.y += p.vy * dt;
                    p.rot += p.vr * dt;
                    if (p.life >= p.maxLife || p.y < -40) respawn(p, w, h, false);
                }
            }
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
        if (particles.isEmpty()) return;
        Path heart = GlyphView.parse(MaterialPaths.pathFor(Glyph.HEART));
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setStyle(Paint.Style.FILL);
        float density = getResources().getDisplayMetrics().density;
        for (Particle p : particles) {
            float lifeRatio = p.life / p.maxLife;
            float alpha = lifeRatio < 0.12f ? lifeRatio / 0.12f
                : lifeRatio > 0.7f ? (1f - lifeRatio) / 0.3f : 1f;
            paint.setColor(colorArgb);
            paint.setAlpha(Math.max(0, Math.min(255, (int) (alpha * 255))));
            canvas.save();
            canvas.translate(p.x, p.y);
            canvas.rotate(p.rot);
            float s = p.scale * density / 24f * 18f;
            canvas.scale(s, s);
            canvas.translate(-12, -12);
            canvas.drawPath(heart, paint);
            canvas.restore();
        }
    }
}
