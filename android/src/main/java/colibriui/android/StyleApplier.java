package colibriui.android;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.TextPaint;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import colibriui.core.Alignment;
import colibriui.core.Padding;
import colibriui.core.Style;

/**
 * Aplica un {@link Style} (inmutable, solo campos no-nulos) mutando una View.
 * Solo se toca lo definido en el estilo; el resto conserva lo que el
 * renderer o el tema por defecto ya pusieron.
 *
 * <p>Limitacion conocida (MVP): {@code width}/{@code height}/{@code margin}
 * escriben en los LayoutParams actuales; si un contenedor padre asigna
 * LayoutParams nuevos despues (p. ej. Screen con el cuerpo), esos valores
 * se pierden. Padding/fondo/texto no tienen este problema.
 */
public final class StyleApplier {
    private final Context ctx;

    public StyleApplier(Context ctx) { this.ctx = ctx; }

    public int dp(double v) {
        return (int) Math.round(v * ctx.getResources().getDisplayMetrics().density);
    }

    public void apply(View v, Style s) {
        if (s == null) return;

        // --- padding (interno) ---
        Padding p = s.padding();
        if (p != null) {
            v.setPadding(dp(p.left()), dp(p.top()), dp(p.right()), dp(p.bottom()));
        }

        // --- fondo / radio / borde ---
        if (s.background() != null || s.radius() != null || s.borderWidth() != null) {
            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.RECTANGLE);
            if (s.radius() != null) {
                bg.setCornerRadius(dp(s.radius()));
            } else if (v.getBackground() instanceof GradientDrawable previous && previous.getCornerRadius() > 0) {
                // Composicion de estilos anidados (p. ej. Chip + .style(...)):
                // conservar el radio que ya puso el estilo interior.
                bg.setCornerRadius(previous.getCornerRadius());
            }
            bg.setColor(s.background() != null ? s.background().toArgb() : android.graphics.Color.TRANSPARENT);
            if (s.borderWidth() != null && s.borderColor() != null) {
                bg.setStroke(dp(s.borderWidth()), s.borderColor().toArgb());
            }
            v.setBackground(bg);
        }

        // --- texto (solo TextView y derivados: TextView, Button, EditText...) ---
        if (v instanceof TextView tv) {
            if (s.fontSize() != null) {
                tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, s.fontSize().floatValue());
            }
            if (s.color() != null) tv.setTextColor(s.color().toArgb());
            if (s.isBold() != null || s.isItalic() != null) {
                int style = Typeface.NORMAL;
                if (Boolean.TRUE.equals(s.isBold())) style |= Typeface.BOLD;
                if (Boolean.TRUE.equals(s.isItalic())) style |= Typeface.ITALIC;
                TextPaint paint = tv.getPaint();
                Typeface current = paint.getTypeface();
                int currentStyle = current != null ? current.getStyle() : Typeface.NORMAL;
                // Si no se define un campo, se conserva el del typeface actual.
                if (s.isBold() == null && (currentStyle & Typeface.BOLD) != 0) style |= Typeface.BOLD;
                if (s.isItalic() == null && (currentStyle & Typeface.ITALIC) != 0) style |= Typeface.ITALIC;
                tv.setTypeface(Typeface.defaultFromStyle(style));
            }
            if (s.align() != null) {
                switch (s.align()) {
                    case START   -> tv.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
                    case CENTER  -> tv.setGravity(Gravity.CENTER);
                    case END     -> tv.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
                    case JUSTIFY -> {
                        tv.setGravity(Gravity.START);
                        if (Build.VERSION.SDK_INT >= 26) {
                            tv.setJustificationMode(android.text.Layout.JUSTIFICATION_MODE_INTER_WORD);
                        }
                    }
                }
            }
        }

        // --- contenedores: align() fija la gravedad del eje cruzado ---
        // (START en una Row = hijos arriba, no centrados; en una Column =
        // hijos a la izquierda).
        if (v instanceof android.widget.LinearLayout ll && s.align() != null) {
            boolean horizontal = ll.getOrientation() == android.widget.LinearLayout.HORIZONTAL;
            int g = switch (s.align()) {
                case START, JUSTIFY -> horizontal ? Gravity.TOP : Gravity.START;
                case CENTER -> horizontal ? Gravity.CENTER_VERTICAL : Gravity.CENTER_HORIZONTAL;
                case END -> horizontal ? Gravity.BOTTOM : Gravity.END;
            };
            ll.setGravity(g);
        }

        // --- glyphs: el color del estilo manda sobre el color del icono ---
        if (v instanceof GlyphView gv && s.color() != null) {
            gv.setGlyphColor(s.color().toArgb());
        }

        // --- tamano / margen (LayoutParams) ---
        if (s.width() != null || s.height() != null || s.margin() != null) {
            ViewGroup.LayoutParams lp = v.getLayoutParams();
            if (lp == null) {
                lp = new ViewGroup.MarginLayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                v.setLayoutParams(lp);
            }
            if (s.width() != null)  lp.width = dp(s.width());
            if (s.height() != null) lp.height = dp(s.height());
            if (s.margin() != null && lp instanceof ViewGroup.MarginLayoutParams mlp) {
                Padding m = s.margin();
                mlp.setMargins(dp(m.left()), dp(m.top()), dp(m.right()), dp(m.bottom()));
            }
        }

        // --- opacidad / elevacion ---
        if (s.opacity() != null) {
            double o = Math.max(0.0, Math.min(1.0, s.opacity()));
            v.setAlpha((float) o);
        }
        if (s.elevation() != null) {
            v.setElevation(dp(s.elevation()));
        }
    }
}
