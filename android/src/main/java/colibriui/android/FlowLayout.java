package colibriui.android;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

import java.util.ArrayList;
import java.util.List;

/**
 * Layout de flujo: coloca los hijos en filas, saltando a la siguiente cuando
 * no caben en el ancho disponible (el "Wrap" de verdad). Respeta los margenes
 * de cada hijo y los LayoutParams explicitos (> 0 se miden exactos, p. ej. Gap).
 */
final class FlowLayout extends ViewGroup {

    private final List<List<View>> lines = new ArrayList<>();
    private final List<Integer> lineHeights = new ArrayList<>();

    FlowLayout(Context ctx) {
        super(ctx);
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int maxWidth = MeasureSpec.getSize(widthSpec) - getPaddingLeft() - getPaddingRight();
        int widthMode = MeasureSpec.getMode(widthSpec);
        // Sin ancho exacto (AT_MOST/UNSPECIFIED) se mide con un limite generoso.
        int limit = (widthMode == MeasureSpec.EXACTLY || widthMode == MeasureSpec.AT_MOST)
            ? Math.max(0, maxWidth) : Integer.MAX_VALUE / 4;

        lines.clear();
        lineHeights.clear();
        List<View> line = new ArrayList<>();
        int lineWidth = 0, lineHeight = 0, totalHeight = 0, widest = 0;
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            if (child.getVisibility() == GONE) continue;
            MarginLayoutParams lp = (MarginLayoutParams) child.getLayoutParams();
            int wSpec = lp.width > 0 ? MeasureSpec.makeMeasureSpec(lp.width, MeasureSpec.EXACTLY)
                : MeasureSpec.makeMeasureSpec(limit, MeasureSpec.AT_MOST);
            int hSpec = lp.height > 0 ? MeasureSpec.makeMeasureSpec(lp.height, MeasureSpec.EXACTLY)
                : MeasureSpec.makeMeasureSpec(Integer.MAX_VALUE / 4, MeasureSpec.AT_MOST);
            child.measure(wSpec, hSpec);
            int cw = child.getMeasuredWidth() + lp.leftMargin + lp.rightMargin;
            int ch = child.getMeasuredHeight() + lp.topMargin + lp.bottomMargin;
            if (!line.isEmpty() && lineWidth + cw > limit) {
                lines.add(line);
                lineHeights.add(lineHeight);
                totalHeight += lineHeight;
                widest = Math.max(widest, lineWidth);
                line = new ArrayList<>();
                lineWidth = 0;
                lineHeight = 0;
            }
            line.add(child);
            lineWidth += cw;
            lineHeight = Math.max(lineHeight, ch);
        }
        if (!line.isEmpty()) {
            lines.add(line);
            lineHeights.add(lineHeight);
            totalHeight += lineHeight;
            widest = Math.max(widest, lineWidth);
        }

        int desiredWidth = widest + getPaddingLeft() + getPaddingRight();
        int desiredHeight = totalHeight + getPaddingTop() + getPaddingBottom();
        setMeasuredDimension(
            resolveSize(desiredWidth, widthSpec),
            resolveSize(desiredHeight, heightSpec));
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        int y = getPaddingTop();
        for (int li = 0; li < lines.size(); li++) {
            int x = getPaddingLeft();
            int lh = lineHeights.get(li);
            for (View child : lines.get(li)) {
                MarginLayoutParams lp = (MarginLayoutParams) child.getLayoutParams();
                int cx = x + lp.leftMargin;
                int cy = y + lp.topMargin;
                child.layout(cx, cy,
                    cx + child.getMeasuredWidth(),
                    cy + child.getMeasuredHeight());
                x += lp.leftMargin + child.getMeasuredWidth() + lp.rightMargin;
            }
            y += lh;
        }
    }

    @Override
    public LayoutParams generateLayoutParams(android.util.AttributeSet attrs) {
        return new MarginLayoutParams(getContext(), attrs);
    }

    @Override
    protected LayoutParams generateDefaultLayoutParams() {
        return new MarginLayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
    }

    @Override
    protected boolean checkLayoutParams(LayoutParams p) {
        return p instanceof MarginLayoutParams;
    }
}
