package colibriui.android;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

/**
 * Layout de un hijo alineado por fracciones -1..1 (como Flutter Align).
 *
 * <p>Sin factor, el eje se expande a la cota del padre si esta acotado
 * (EXACTLY/AT_MOST) y envuelve al hijo si no lo esta. Con factor, el tamano
 * deseado es hijo × factor (el padre puede caparlo via resolveSize) y el
 * hijo desborda si el factor es &lt; 1, como en Flutter. El hijo se mide con
 * {@code measureChildWithMargins}: respetan sus LayoutParams exactos, sus
 * margenes y los limites del padre (un texto largo envuelve en vez de
 * desbordar en horizontal cuando hay cota).</p>
 */
final class AlignLayout extends ViewGroup {
    private final double alignX;
    private final double alignY;
    private final Double widthFactor;
    private final Double heightFactor;

    AlignLayout(Context ctx, double alignX, double alignY, Double widthFactor, Double heightFactor) {
        super(ctx);
        this.alignX = alignX;
        this.alignY = alignY;
        this.widthFactor = widthFactor;
        this.heightFactor = heightFactor;
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int maxChildW = 0, maxChildH = 0;
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            if (child.getVisibility() == GONE) continue;
            MarginLayoutParams lp = marginsOf(child);
            int childWSpec = getChildMeasureSpec(widthSpec,
                getPaddingLeft() + getPaddingRight() + lp.leftMargin + lp.rightMargin, lp.width);
            int childHSpec = getChildMeasureSpec(heightSpec,
                getPaddingTop() + getPaddingBottom() + lp.topMargin + lp.bottomMargin, lp.height);
            child.measure(childWSpec, childHSpec);
            maxChildW = Math.max(maxChildW,
                child.getMeasuredWidth() + lp.leftMargin + lp.rightMargin);
            maxChildH = Math.max(maxChildH,
                child.getMeasuredHeight() + lp.topMargin + lp.bottomMargin);
        }
        int padW = getPaddingLeft() + getPaddingRight();
        int padH = getPaddingTop() + getPaddingBottom();
        int desiredW = desired(widthFactor, maxChildW, widthSpec) + padW;
        int desiredH = desired(heightFactor, maxChildH, heightSpec) + padH;
        setMeasuredDimension(resolveSize(desiredW, widthSpec), resolveSize(desiredH, heightSpec));
    }

    private static int desired(Double factor, int childSize, int spec) {
        if (factor != null) return Math.round(childSize * factor.floatValue());
        int mode = MeasureSpec.getMode(spec);
        if (mode == MeasureSpec.EXACTLY || mode == MeasureSpec.AT_MOST) {
            return MeasureSpec.getSize(spec);
        }
        return childSize;
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        int availW = (r - l) - getPaddingLeft() - getPaddingRight();
        int availH = (b - t) - getPaddingTop() - getPaddingBottom();
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            if (child.getVisibility() == GONE) continue;
            MarginLayoutParams lp = marginsOf(child);
            int cw = child.getMeasuredWidth() + lp.leftMargin + lp.rightMargin;
            int ch = child.getMeasuredHeight() + lp.topMargin + lp.bottomMargin;
            int x = getPaddingLeft() + Math.round((availW - cw) * (float) ((alignX + 1) / 2.0)) + lp.leftMargin;
            int y = getPaddingTop() + Math.round((availH - ch) * (float) ((alignY + 1) / 2.0)) + lp.topMargin;
            child.layout(x, y, x + child.getMeasuredWidth(), y + child.getMeasuredHeight());
        }
    }

    /** Margenes del hijo, seguros ante LayoutParams planos (p. ej. desde otros contenedores). */
    private static MarginLayoutParams marginsOf(View child) {
        LayoutParams lp = child.getLayoutParams();
        if (lp instanceof MarginLayoutParams m) return m;
        return new MarginLayoutParams(
            lp != null ? lp.width : LayoutParams.WRAP_CONTENT,
            lp != null ? lp.height : LayoutParams.WRAP_CONTENT);
    }

    @Override
    protected boolean checkLayoutParams(ViewGroup.LayoutParams p) {
        return p instanceof MarginLayoutParams;
    }

    @Override
    protected LayoutParams generateDefaultLayoutParams() {
        return new MarginLayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
    }

    @Override
    public LayoutParams generateLayoutParams(android.util.AttributeSet attrs) {
        return new MarginLayoutParams(getContext(), attrs);
    }
}
