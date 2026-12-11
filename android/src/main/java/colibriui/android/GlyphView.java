package colibriui.android;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

import java.util.EnumMap;
import java.util.Map;

import colibriui.core.Glyph;

/**
 * Icono vectorial del framework (conjunto predefinido estilo Flutter: Glyph.HOME, PERSON…).
 *
 * <p>Dibuja los <b>paths oficiales de Material Icons</b> (24×24, ver
 * {@link MaterialPaths}) con Canvas: siluetas profesionales escalables a
 * cualquier tamaño y con el color que pida el contexto (tema), sin
 * depender de fuentes ni de los drawables del sistema.
 */
public final class GlyphView extends View {
    private static final Map<Glyph, Path> CACHE = new EnumMap<>(Glyph.class);

    private final Glyph glyph;
    private int colorArgb;

    public GlyphView(Context ctx, Glyph glyph, int colorArgb) {
        super(ctx);
        this.glyph = glyph;
        this.colorArgb = colorArgb;
    }

    public void setGlyphColor(int argb) {
        colorArgb = argb;
        invalidate();
    }

    public Glyph glyph() { return glyph; }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int size = Math.max(getSuggestedMinimumWidth(), getSuggestedMinimumHeight());
        setMeasuredDimension(resolveSize(size, widthSpec), resolveSize(size, heightSpec));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (glyph == null) return;
        float unit = Math.min(getWidth(), getHeight()) / 24f;
        if (unit <= 0) return;
        Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        fill.setColor(colorArgb);
        fill.setStyle(Paint.Style.FILL);
        canvas.save();
        canvas.translate((getWidth() - 24 * unit) / 2f, (getHeight() - 24 * unit) / 2f);
        canvas.scale(unit, unit);
        canvas.drawPath(pathFor(glyph), fill);
        canvas.restore();
    }

    private static Path pathFor(Glyph glyph) {
        synchronized (CACHE) {
            Path cached = CACHE.get(glyph);
            if (cached == null) {
                cached = parse(MaterialPaths.pathFor(glyph));
                CACHE.put(glyph, cached);
            }
            return cached;
        }
    }

    // ---------- parser de paths SVG (M,L,H,V,C,S,Q,T,A,Z absolutos y relativos) ----------

    private static final class Cursor {
        final String s;
        int i;
        Cursor(String s) { this.s = s; }
        boolean eof() { return i >= s.length(); }
        char peek() { return eof() ? '\0' : s.charAt(i); }
        void skipSeparators() {
            while (i < s.length()) {
                char c = s.charAt(i);
                if (c == ' ' || c == ',' || c == '\t' || c == '\n' || c == '\r') i++;
                else break;
            }
        }
        boolean atCommand() {
            skipSeparators();
            if (eof()) return true;
            char c = peek();
            return (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z');
        }
        float number() {
            skipSeparators();
            int start = i;
            if (peek() == '+' || peek() == '-') i++;
            boolean dotSeen = false;
            while (!eof()) {
                char c = s.charAt(i);
                if (c >= '0' && c <= '9') { i++; continue; }
                if (c == '.' && !dotSeen) { dotSeen = true; i++; continue; }
                if ((c == 'e' || c == 'E') && i > start) {
                    i++;
                    if (peek() == '+' || peek() == '-') i++;
                    continue;
                }
                break;
            }
            return Float.parseFloat(s.substring(start, i));
        }
        boolean flag() {
            skipSeparators();
            char c = peek();
            i++;
            return c == '1';
        }
    }

    private static double angleBetween(double ux, double uy, double vx, double vy) {
        double dot = ux * vx + uy * vy;
        double len = Math.sqrt((ux * ux + uy * uy) * (vx * vx + vy * vy));
        double ang = Math.acos(Math.max(-1, Math.min(1, dot / len)));
        if (ux * vy - uy * vx < 0) ang = -ang;
        return Math.toDegrees(ang);
    }

    private static void arcTo(Path p, float x1, float y1, float rx, float ry, float phiDeg,
                              boolean largeArc, boolean sweep, float x2, float y2) {
        double rad = Math.toRadians(phiDeg % 360);
        double cosPhi = Math.cos(rad), sinPhi = Math.sin(rad);
        double dx = (x1 - x2) / 2.0, dy = (y1 - y2) / 2.0;
        double x1p = cosPhi * dx + sinPhi * dy;
        double y1p = -sinPhi * dx + cosPhi * dy;
        double lambda = (x1p * x1p) / (rx * rx) + (y1p * y1p) / (ry * ry);
        if (lambda > 1) {
            double s = Math.sqrt(lambda);
            rx *= s; ry *= s;
        }
        double num = (double) rx * rx * ry * ry - (double) rx * rx * y1p * y1p - (double) ry * ry * x1p * x1p;
        double den = (double) rx * rx * y1p * y1p + (double) ry * ry * x1p * x1p;
        double co = Math.sqrt(Math.max(0, num / Math.max(den, 1e-12)));
        if (largeArc == sweep) co = -co;
        double cxp = co * rx * y1p / ry;
        double cyp = co * -ry * x1p / rx;
        double cx = cosPhi * cxp - sinPhi * cyp + (x1 + x2) / 2.0;
        double cy = sinPhi * cxp + cosPhi * cyp + (y1 + y2) / 2.0;
        double start = angleBetween(1, 0, (x1p - cxp) / rx, (y1p - cyp) / ry);
        double delta = angleBetween((x1p - cxp) / rx, (y1p - cyp) / ry, (-x1p - cxp) / rx, (-y1p - cyp) / ry);
        if (!sweep && delta > 0) delta -= 360;
        if (sweep && delta < 0) delta += 360;
        p.arcTo(new RectF((float) (cx - rx), (float) (cy - ry), (float) (cx + rx), (float) (cy + ry)),
            (float) start, (float) delta, false);
    }

    static Path parse(String d) {
        Path p = new Path();
        Cursor cur = new Cursor(d);
        float x = 0, y = 0, startX = 0, startY = 0;
        float prevC2x = 0, prevC2y = 0, prevQx = 0, prevQy = 0;
        boolean hasC = false, hasQ = false;
        while (true) {
            cur.skipSeparators();
            if (cur.eof()) break;
            char cmd = cur.s.charAt(cur.i);
            if (!Character.isLetter(cmd)) break;
            cur.i++;
            boolean rel = Character.isLowerCase(cmd);
            char up = Character.toUpperCase(cmd);
            if (up == 'Z') {
                p.close();
                x = startX; y = startY;
                hasC = hasQ = false;
                continue;
            }
            boolean firstMove = up == 'M';
            while (!cur.atCommand()) {
                switch (up) {
                    case 'M' -> {
                        float nx = cur.number(), ny = cur.number();
                        if (rel) { nx += x; ny += y; }
                        if (firstMove) { p.moveTo(nx, ny); startX = nx; startY = ny; firstMove = false; }
                        else p.lineTo(nx, ny);
                        x = nx; y = ny; hasC = hasQ = false;
                    }
                    case 'L' -> {
                        float nx = cur.number(), ny = cur.number();
                        if (rel) { nx += x; ny += y; }
                        p.lineTo(nx, ny);
                        x = nx; y = ny; hasC = hasQ = false;
                    }
                    case 'H' -> {
                        float nx = cur.number();
                        if (rel) nx += x;
                        p.lineTo(nx, y);
                        x = nx; hasC = hasQ = false;
                    }
                    case 'V' -> {
                        float ny = cur.number();
                        if (rel) ny += y;
                        p.lineTo(x, ny);
                        y = ny; hasC = hasQ = false;
                    }
                    case 'C' -> {
                        float x1 = cur.number() + (rel ? x : 0), y1 = cur.number() + (rel ? y : 0);
                        float x2 = cur.number() + (rel ? x : 0), y2 = cur.number() + (rel ? y : 0);
                        float nx = cur.number() + (rel ? x : 0), ny = cur.number() + (rel ? y : 0);
                        p.cubicTo(x1, y1, x2, y2, nx, ny);
                        prevC2x = x2; prevC2y = y2; hasC = true; hasQ = false;
                        x = nx; y = ny;
                    }
                    case 'S' -> {
                        float x1 = hasC ? 2 * x - prevC2x : x;
                        float y1 = hasC ? 2 * y - prevC2y : y;
                        float x2 = cur.number() + (rel ? x : 0), y2 = cur.number() + (rel ? y : 0);
                        float nx = cur.number() + (rel ? x : 0), ny = cur.number() + (rel ? y : 0);
                        p.cubicTo(x1, y1, x2, y2, nx, ny);
                        prevC2x = x2; prevC2y = y2; hasC = true; hasQ = false;
                        x = nx; y = ny;
                    }
                    case 'Q' -> {
                        float qx = cur.number() + (rel ? x : 0), qy = cur.number() + (rel ? y : 0);
                        float nx = cur.number() + (rel ? x : 0), ny = cur.number() + (rel ? y : 0);
                        p.quadTo(qx, qy, nx, ny);
                        prevQx = qx; prevQy = qy; hasQ = true; hasC = false;
                        x = nx; y = ny;
                    }
                    case 'T' -> {
                        float qx = hasQ ? 2 * x - prevQx : x;
                        float qy = hasQ ? 2 * y - prevQy : y;
                        float nx = cur.number() + (rel ? x : 0), ny = cur.number() + (rel ? y : 0);
                        p.quadTo(qx, qy, nx, ny);
                        prevQx = qx; prevQy = qy; hasQ = true; hasC = false;
                        x = nx; y = ny;
                    }
                    case 'A' -> {
                        float rx = cur.number(), ry = cur.number(), phi = cur.number();
                        boolean large = cur.flag(), sweep = cur.flag();
                        float nx = cur.number() + (rel ? x : 0), ny = cur.number() + (rel ? y : 0);
                        arcTo(p, x, y, rx, ry, phi, large, sweep, nx, ny);
                        x = nx; y = ny; hasC = hasQ = false;
                    }
                    default -> { return p; }
                }
            }
        }
        return p;
    }
}
