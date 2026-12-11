package colibriui.android;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ScrollView;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Lista virtualizada dentro de un ScrollView: mide alturas reales solo de
 * los items visibles (con estimacion por media para el resto), recicla las
 * vistas que salen de pantalla y mantiene la altura total con estimaciones.
 * Con 1000 items el coste de medida/layout es como con 10.
 */
final class VirtualListView extends ViewGroup {

    interface Factory {
        View create(int index);
    }

    private final int count;
    private final Factory factory;
    private final Map<Integer, Float> measuredHeights = new HashMap<>();
    private final Map<Integer, View> active = new HashMap<>();
    private float averageHeight = -1;

    VirtualListView(Context ctx, int count, Factory factory) {
        super(ctx);
        this.count = Math.max(0, count);
        this.factory = factory;
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        ViewGroup parent = (ViewGroup) getParent();
        if (parent instanceof ScrollView scroll) {
            scroll.setOnScrollChangeListener((v, x, y, ox, oy) -> requestLayout());
        }
    }

    private float heightOf(int index) {
        Float measured = measuredHeights.get(index);
        if (measured != null) return measured;
        return averageHeight > 0 ? averageHeight : 56 * getResources().getDisplayMetrics().density;
    }

    private float totalHeight() {
        float total = 0;
        for (int i = 0; i < count; i++) total += heightOf(i);
        return total;
    }

    private int indexAt(float y) {
        float acc = 0;
        for (int i = 0; i < count; i++) {
            float h = heightOf(i);
            if (y < acc + h) return i;
            acc += h;
        }
        return Math.max(0, count - 1);
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int width = MeasureSpec.getMode(widthSpec) == MeasureSpec.UNSPECIFIED
            ? (int) (360 * getResources().getDisplayMetrics().density)
            : MeasureSpec.getSize(widthSpec);
        float total = totalHeight();
        setMeasuredDimension(width, (int) Math.ceil(total));
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        int width = r - l;
        if (width <= 0 || count == 0) {
            detachAll();
            return;
        }
        // Scroll offset real: lo lleva el ScrollView padre.
        float scrollY = 0;
        float viewportH = getHeight();
        ViewGroup parent = (ViewGroup) getParent();
        if (parent instanceof ScrollView) {
            scrollY = parent.getScrollY();
            viewportH = parent.getHeight();
        }
        if (viewportH <= 0) viewportH = getHeight();

        int first = indexAt(scrollY);
        int last = indexAt(scrollY + Math.max(viewportH, 1));
        int from = Math.max(0, first - 2);
        int to = Math.min(count - 1, last + 2);

        // Reciclar: fuera de ventana se eliminan las vistas.
        Iterator<Map.Entry<Integer, View>> it = active.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, View> e = it.next();
            if (e.getKey() < from || e.getKey() > to) {
                removeView(e.getValue());
                it.remove();
            }
        }

        float y = 0;
        for (int i = 0; i < from; i++) y += heightOf(i);
        boolean heightsChanged = false;
        for (int i = from; i <= to; i++) {
            View child = active.get(i);
            if (child == null) {
                child = factory.create(i);
                active.put(i, child);
                addView(child);
            }
            int wSpec = MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY);
            int hSpec = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED);
            child.measure(wSpec, hSpec);
            float measured = child.getMeasuredHeight();
            Float previous = measuredHeights.get(i);
            if (previous == null || Math.abs(previous - measured) > 1) {
                measuredHeights.put(i, measured);
                heightsChanged = true;
            }
            child.layout(0, (int) y, width, (int) (y + measured));
            y += measured;
        }
        recomputeAverage();
        if (heightsChanged) {
            // La altura total cambio: re-medir el contenedor (ScrollView se ajusta).
            // OJO: requestLayout() directo durante onLayout se pierde (la
            // traversal en curso lo consume sin re-medir): la lista quedaba
            // clavada en la altura estimada inicial recortando el resto.
            // Diferido con post() la segunda pasada si ocurre.
            post(() -> requestLayout());
        }
    }

    private void recomputeAverage() {
        if (measuredHeights.isEmpty()) return;
        float sum = 0;
        for (float h : measuredHeights.values()) sum += h;
        averageHeight = sum / measuredHeights.size();
    }

    private void detachAll() {
        for (View v : active.values()) removeView(v);
        active.clear();
    }
}
