package colibriui.android;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

import colibriui.core.State;

/** Brujula dibujada: aro, marcas N/E/S/O y aguja que gira con el rumbo. */
final class CompassView extends View {
    private final State<Double> heading;
    private final Runnable observer = this::invalidateSoon;
    private boolean subscribed;

    CompassView(Context ctx, State<Double> heading) {
        super(ctx);
        this.heading = heading;
    }

    // Suscripcion simetrica al ciclo de la ventana: sin esto, cada instancia
    // cacheada/evictada dejaba un observer vivo para siempre en el State.
    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (!subscribed) { heading.observe(observer); subscribed = true; }
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (subscribed) { heading.unsubscribe(observer); subscribed = false; }
    }

    private void invalidateSoon() { postInvalidateOnAnimation(); }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float cx = getWidth() / 2f, cy = getHeight() / 2f;
        float r = Math.min(getWidth(), getHeight()) / 2f;
        float density = getResources().getDisplayMetrics().density;

        Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
        ring.setStyle(Paint.Style.STROKE);
        ring.setStrokeWidth(2 * density);
        ring.setColor(0xCCFFFFFF);
        ring.setShadowLayer(6 * density, 0, 2 * density, 0x66000000);
        setLayerType(LAYER_TYPE_SOFTWARE, ring);
        canvas.drawCircle(cx, cy, r * 0.92f, ring);

        Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
        text.setColor(Color.WHITE);
        text.setTextAlign(Paint.Align.CENTER);
        text.setTextSize(11 * density);
        text.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        text.setShadowLayer(4 * density, 0, 1 * density, 0xAA000000);
        setLayerType(LAYER_TYPE_SOFTWARE, text);
        float tr = r * 0.68f;
        canvas.drawText("N", cx, cy - tr + 4 * density, text);
        canvas.drawText("E", cx + tr, cy + 4 * density, text);
        canvas.drawText("S", cx, cy + tr + 4 * density, text);
        canvas.drawText("O", cx - tr, cy + 4 * density, text);

        double hdg = heading.get() == null ? 0 : heading.get();
        canvas.save();
        canvas.translate(cx, cy);
        canvas.rotate((float) -hdg);
        Paint needle = new Paint(Paint.ANTI_ALIAS_FLAG);
        needle.setColor(0xFFFF5252);
        Path tri = new Path();
        tri.moveTo(0, -r * 0.62f);
        tri.lineTo(5 * density, 0);
        tri.lineTo(-5 * density, 0);
        tri.close();
        canvas.drawPath(tri, needle);
        needle.setColor(0xFFE0E0E0);
        Path tail = new Path();
        tail.moveTo(0, r * 0.42f);
        tail.lineTo(4 * density, 0);
        tail.lineTo(-4 * density, 0);
        tail.close();
        canvas.drawPath(tail, needle);
        canvas.restore();

        Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
        dot.setColor(Color.WHITE);
        dot.setShadowLayer(4 * density, 0, 1 * density, 0xAA000000);
        canvas.drawCircle(cx, cy, 3.5f * density, dot);
    }
}
