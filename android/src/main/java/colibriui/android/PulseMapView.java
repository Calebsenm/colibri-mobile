package colibriui.android;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

import colibriui.core.State;
import colibriui.core.nodes.media.MapPin;

/**
 * Mapa estilizado (sin SDK externo): fondo con calles/parques, pins con
 * pulso para los "live" y clustering por proximidad cuando se juntan.
 * Tocar un pin/cluster actualiza el State selected.
 */
final class PulseMapView extends View {
    private final List<MapPin> pins;
    private final State<Integer> selected;
    private float pulsePhase;
    private ValueAnimator animator;

    PulseMapView(Context ctx, List<MapPin> pins, State<Integer> selected) {
        super(ctx);
        this.pins = pins;
        this.selected = selected;
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(2000);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.addUpdateListener(a -> {
            pulsePhase = (Float) a.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (animator != null) animator.cancel();
    }

    private static final class Cluster {
        float cx, cy;
        final List<Integer> members = new ArrayList<>();
    }

    private List<Cluster> clusters(float w, float h) {
        float density = getResources().getDisplayMetrics().density;
        float threshold = 56 * density;
        List<Cluster> out = new ArrayList<>();
        for (int i = 0; i < pins.size(); i++) {
            float px = (float) pins.get(i).x() * w;
            float py = (float) pins.get(i).y() * h;
            Cluster found = null;
            for (Cluster cl : out) {
                if (Math.hypot(cl.cx - px, cl.cy - py) < threshold) { found = cl; break; }
            }
            if (found == null) {
                found = new Cluster();
                found.cx = px; found.cy = py;
                out.add(found);
            } else {
                int n = found.members.size();
                found.cx = (found.cx * n + px) / (n + 1);
                found.cy = (found.cy * n + py) / (n + 1);
            }
            found.members.add(i);
        }
        return out;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth(), h = getHeight();
        if (w == 0 || h == 0) return;
        float density = getResources().getDisplayMetrics().density;

        // Fondo: ciudad estilizada
        Paint bg = new Paint();
        bg.setColor(0xFFE9EDE4);
        canvas.drawRect(0, 0, w, h, bg);
        Paint park = new Paint(Paint.ANTI_ALIAS_FLAG);
        park.setColor(0xFFC5DFB8);
        canvas.drawCircle(w * 0.18f, h * 0.3f, 70 * density, park);
        canvas.drawCircle(w * 0.82f, h * 0.72f, 90 * density, park);
        canvas.drawCircle(w * 0.65f, h * 0.15f, 46 * density, park);
        Paint river = new Paint(Paint.ANTI_ALIAS_FLAG);
        river.setColor(0xFFBFE3F2);
        river.setStyle(Paint.Style.STROKE);
        river.setStrokeWidth(16 * density);
        Path riverPath = new Path();
        riverPath.moveTo(-20, h * 0.55f);
        riverPath.cubicTo(w * 0.3f, h * 0.4f, w * 0.55f, h * 0.75f, w + 20, h * 0.6f);
        canvas.drawPath(riverPath, river);
        Paint street = new Paint(Paint.ANTI_ALIAS_FLAG);
        street.setColor(0xFFFFFFFF);
        street.setStrokeWidth(7 * density);
        for (int i = 1; i <= 4; i++) {
            canvas.drawLine(w * i / 5f, 0, w * i / 5f + w * 0.04f, h, street);
            canvas.drawLine(0, h * i / 5f, w, h * i / 5f - h * 0.03f, street);
        }

        // Pins y clusters
        Paint pinPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint pulsePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(android.graphics.Color.WHITE);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        textPaint.setTextSize(13 * density);
        int selectedIdx = selected.get() == null ? -1 : selected.get();
        for (Cluster cl : clusters(w, h)) {
            boolean isCluster = cl.members.size() > 1;
            boolean anyLive = false;
            boolean anySelected = false;
            for (int idx : cl.members) {
                if (pins.get(idx).live()) anyLive = true;
                if (idx == selectedIdx) anySelected = true;
            }
            float r = (isCluster ? 17 : 12) * density;
            if (anyLive) {
                float pr = r + pulsePhase * 26 * density;
                pulsePaint.setColor(0xFFE53935);
                pulsePaint.setAlpha((int) ((1f - pulsePhase) * 110));
                pulsePaint.setStyle(Paint.Style.STROKE);
                pulsePaint.setStrokeWidth(2.4f * density);
                canvas.drawCircle(cl.cx, cl.cy, pr, pulsePaint);
            }
            pinPaint.setColor(anySelected ? 0xFF3F51B5 : anyLive ? 0xFFE53935 : 0xFF5C6BC0);
            pinPaint.setStyle(Paint.Style.FILL);
            canvas.drawCircle(cl.cx, cl.cy - r * 0.35f, r, pinPaint);
            Path tip = new Path();
            tip.moveTo(cl.cx - r * 0.72f, cl.cy - r * 0.05f);
            tip.lineTo(cl.cx + r * 0.72f, cl.cy - r * 0.05f);
            tip.lineTo(cl.cx, cl.cy + r * 1.25f);
            tip.close();
            canvas.drawPath(tip, pinPaint);
            if (isCluster) {
                canvas.drawText(String.valueOf(cl.members.size()), cl.cx, cl.cy - r * 0.35f + 5 * density, textPaint);
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!isEnabled()) return super.onTouchEvent(event);
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            float w = getWidth(), h = getHeight();
            float density = getResources().getDisplayMetrics().density;
            Cluster best = null;
            float bestDist = Float.MAX_VALUE;
            for (Cluster cl : clusters(w, h)) {
                float d = (float) Math.hypot(cl.cx - event.getX(), cl.cy - event.getY());
                if (d < bestDist) { bestDist = d; best = cl; }
            }
            if (best != null && bestDist < 56 * density) {
                selected.set(best.members.get(0));
                invalidate();
                return true;
            }
        }
        return super.onTouchEvent(event);
    }
}
