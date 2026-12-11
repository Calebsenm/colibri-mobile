package colibriui.android;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.HorizontalScrollView;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toolbar;
import android.widget.VideoView;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Objects;

import colibriui.core.Color;
import colibriui.core.Component;
import colibriui.core.Glyph;
import colibriui.core.Gradient;
import colibriui.core.Screen;
import colibriui.core.State;
import colibriui.core.Style;
import colibriui.core.nodes.AnimKind;
import colibriui.core.nodes.ContentDescriptionNode;
import colibriui.core.nodes.AnimNode;
import colibriui.core.nodes.AnimatedCrossfadeNode;
import colibriui.core.nodes.AnimatedVisibilityNode;
import colibriui.core.nodes.ClickableNode;
import colibriui.core.nodes.RippleNode;
import colibriui.core.nodes.StyledNode;
import colibriui.core.nodes.buttons.ChipNode;
import colibriui.core.nodes.buttons.FabExtendedNode;
import colibriui.core.nodes.buttons.PillNode;
import colibriui.core.nodes.buttons.TrendNode;
import colibriui.core.nodes.buttons.DangerButtonNode;
import colibriui.core.nodes.buttons.FabNode;
import colibriui.core.nodes.buttons.GhostButtonNode;
import colibriui.core.nodes.buttons.IconButtonNode;
import colibriui.core.nodes.buttons.PrimaryButtonNode;
import colibriui.core.nodes.buttons.SuccessButtonNode;
import colibriui.core.nodes.containers.AccordionNode;
import colibriui.core.nodes.containers.BottomSheetNode;
import colibriui.core.nodes.containers.AvatarNode;
import colibriui.core.nodes.containers.BreadcrumbNode;
import colibriui.core.nodes.containers.DrawerHeaderNode;
import colibriui.core.nodes.containers.ErrorStateNode;
import colibriui.core.nodes.containers.GradientCardNode;
import colibriui.core.nodes.containers.HeroNode;
import colibriui.core.nodes.containers.SegmentedNode;
import colibriui.core.nodes.containers.StatusDotNode;
import colibriui.core.nodes.containers.BadgeNode;
import colibriui.core.nodes.containers.CardNode;
import colibriui.core.nodes.containers.DrawerNode;
import colibriui.core.nodes.containers.EmptyStateNode;
import colibriui.core.nodes.containers.GridNode;
import colibriui.core.nodes.containers.HeaderNode;
import colibriui.core.nodes.containers.ItemNode;
import colibriui.core.nodes.containers.LazyListNode;
import colibriui.core.nodes.containers.ListNode;
import colibriui.core.nodes.containers.ScreenNode;
import colibriui.core.nodes.LongPressNode;
import colibriui.core.nodes.containers.ScrollHorizontalNode;
import colibriui.core.nodes.containers.ScrollNode;
import colibriui.core.nodes.containers.SectionNode;
import colibriui.core.nodes.containers.Tab;
import colibriui.core.nodes.containers.TabsNode;
import colibriui.core.nodes.DisabledNode;
import colibriui.core.nodes.feedback.DialogNode;
import colibriui.core.nodes.feedback.LoadingNode;
import colibriui.core.nodes.feedback.ProgressBarNode;
import colibriui.core.nodes.feedback.BarChartNode;
import colibriui.core.nodes.feedback.CompassNode;
import colibriui.core.nodes.feedback.LoadingOverlayNode;
import colibriui.core.nodes.feedback.ParticlesNode;
import colibriui.core.nodes.feedback.PieChartNode;
import colibriui.core.nodes.feedback.RollingCounterNode;
import colibriui.core.nodes.feedback.WaveformNode;
import colibriui.core.nodes.feedback.ProgressRingNode;
import colibriui.core.nodes.feedback.PullToRefreshNode;
import colibriui.core.nodes.feedback.RatingInputNode;
import colibriui.core.nodes.feedback.RatingNode;
import colibriui.core.nodes.feedback.SkeletonNode;
import colibriui.core.nodes.feedback.SparklineNode;
import colibriui.core.nodes.input.CheckNode;
import colibriui.core.nodes.input.DatePickerNode;
import colibriui.core.nodes.input.DropdownNode;
import colibriui.core.nodes.input.FieldIconNode;
import colibriui.core.nodes.input.FieldNode;
import colibriui.core.nodes.input.FieldOTPNode;
import colibriui.core.nodes.input.FieldNumberNode;
import colibriui.core.nodes.input.PasswordNode;
import colibriui.core.nodes.input.RadioNode;
import colibriui.core.nodes.input.SearchBarNode;
import colibriui.core.nodes.input.SliderNode;
import colibriui.core.nodes.input.TextAreaNode;
import colibriui.core.nodes.input.TimePickerNode;
import colibriui.core.nodes.input.ToggleNode;
import colibriui.core.nodes.layout.AlignNode;
import colibriui.core.nodes.layout.CenterNode;
import colibriui.core.nodes.layout.PositionedNode;
import colibriui.core.nodes.layout.ColumnNode;
import colibriui.core.nodes.layout.DividerNode;
import colibriui.core.nodes.layout.ExpandedNode;
import colibriui.core.nodes.layout.GapNode;
import colibriui.core.nodes.layout.RowNode;
import colibriui.core.nodes.layout.SpacerNode;
import colibriui.core.nodes.layout.StackNode;
import colibriui.core.nodes.layout.WrapNode;
import colibriui.core.nodes.media.CameraPreviewNode;
import colibriui.core.nodes.media.IconInCircleNode;
import colibriui.core.nodes.media.MapNode;
import colibriui.core.nodes.media.IconNode;
import colibriui.core.nodes.media.ImageRoundedNode;
import colibriui.core.nodes.media.VideoThumbnailNode;
import colibriui.core.nodes.media.ImageFit;
import colibriui.core.nodes.media.ImageNode;
import colibriui.core.nodes.media.SvgNode;
import colibriui.core.nodes.media.VideoNode;
import colibriui.core.nodes.text.BodyNode;
import colibriui.core.nodes.text.CaptionNode;
import colibriui.core.nodes.text.DisplayNode;
import colibriui.core.nodes.text.HeadingNode;
import colibriui.core.nodes.text.LabelNode;
import colibriui.core.nodes.text.SubheadingNode;
import colibriui.theme.Colors;

/**
 * Traduce cada nodo a vistas nativas de Android con un switch exhaustivo
 * sobre la jerarquia sealed de {@link Component}: anadir un nodo nuevo sin
 * su caso aqui es error de compilacion.
 *
 * <p>MVP sin dependencias androidx: solo vistas del framework android.*
 * (Card = FrameLayout con fondo redondeado, Header = Toolbar, FAB =
 * ImageButton circular). Material/RecyclerView quedan como evoluciones
 * (ver docs/diseno.md).
 */
public final class AndroidRenderer {
    private final Context ctx;
    private final StyleApplier styleApplier;

    /**
     * Cache de vistas caras con estado (camara, video, mapa, charts...):
     * en cada rebuild se reutiliza la misma instancia si el nodo es igual
     * (mismos State/valores), evitando recrear camaras, players y
     * reiniciar animaciones en cada cambio de estado de la pantalla.
     */
    // Fuerte y acotado (no debil): con WeakHashMap la GC podia evacuar la
    // entrada entre rebuilds (la clave vieja deja de ser alcanzable) y se
    // recreaba la vista cara (player/camara) con su destello negro.
    private final java.util.Map<Component, View> viewCache =
        java.util.Collections.synchronizedMap(new java.util.LinkedHashMap<>(16, 0.75f, true) {
            @Override protected boolean removeEldestEntry(java.util.Map.Entry<Component, View> eldest) {
                if (size() > 128) {
                    // Al expulsar una vista cara, liberar su player para que no
                    // quede sonando huerfano ni fugue el MediaPlayer.
                    releasePlayersIn(eldest.getValue());
                    return true;
                }
                return false;
            }
        });

    // --- pestanas (BottomNav/TopTabs): instancias ESTABLES entre rebuilds ---
    // Sin esto, cada render llamaba al supplier (FeedScreen::new...) creando
    // pantallas nuevas: estado reseteado en cada rebuild y onMount repetido
    // (sensores/tickers duplicados). Limitacion v0.1: se asume UN widget de
    // pestanas visible por pantalla; las claves son etiqueta+icono.
    private final java.util.Map<String, Screen> tabScreens = new java.util.HashMap<>();
    private final java.util.Set<Screen> tabMounted =
        java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());
    private final java.util.Set<Object> observedTabStates =
        java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
    private final java.util.Map<Screen, Integer> tabIndexByScreen = new java.util.WeakHashMap<>();
    private final android.os.Handler uiHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    private Runnable activeTabsShow;
    private colibriui.core.State<Integer> activeTabSelected;
    private int activeTabsCount;
    private boolean tabShowPending;
    private int lastShownTab = -1;
    private Screen lastShownTabScreen;
    private final Runnable tabSelectedDelegate = () -> runTabsShow();

    private void runTabsShow() {
        Runnable show = activeTabsShow;
        if (show == null) return;
        if (android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) show.run();
        else uiHandler.post(show);
    }

    private static int clampedTab(colibriui.core.State<Integer> sel, int count) {
        int v = sel == null || sel.get() == null ? 0 : sel.get();
        return Math.max(0, Math.min(Math.max(0, count - 1), v));
    }

    /** Libera los VideoPlayerView dentro de un subarbol (al expulsar de cache). */
    private static void releasePlayersIn(View v) {
        if (v == null) return;
        if (v instanceof VideoPlayerView pv) pv.release();
        if (v instanceof ViewGroup g) {
            for (int i = 0; i < g.getChildCount(); i++) releasePlayersIn(g.getChildAt(i));
        }
    }

    /** Callbacks vigentes de SearchBar por placeholder (el de la vista cacheada lee de aquí). */
    private final java.util.Map<String, java.util.function.Consumer<String>> searchLatest =
        new java.util.HashMap<>();

    // --- eco de tecleo: cuando un EditText escribe su propio State, el
    // rebuild resultante NO debe destruir el arbol (mata foco/IME en cada
    // tecla). El host consulta inEcho() y difiere ese rebuild. ---
    private int echoDepth;
    void beginEcho() { echoDepth++; }
    void endEcho() { echoDepth--; }
    boolean inEcho() { return echoDepth > 0; }

    /** Snapshot de foco para restaurarlo tras un rebuild (host y pestañas). */
    static final class FocusSnapshot {
        final View view;
        final int selStart;
        final int selEnd;
        final boolean imeOpen;
        FocusSnapshot(View view, int selStart, int selEnd, boolean imeOpen) {
            this.view = view; this.selStart = selStart; this.selEnd = selEnd; this.imeOpen = imeOpen;
        }
    }

    static FocusSnapshot captureFocus(ViewGroup root, boolean imeOpen) {
        View f = root.findFocus();
        if (f == null) return null;
        int s = -1, e = -1;
        if (f instanceof android.widget.EditText et) {
            s = et.getSelectionStart();
            e = et.getSelectionEnd();
        }
        return new FocusSnapshot(f, s, e, imeOpen);
    }

    /** ¿Está visible el teclado ahora mismo? (API 30+; sin tracking en <30). */
    static boolean imeVisible(View any) {
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            android.view.WindowInsets wi = any.getRootWindowInsets();
            return wi != null && wi.getInsets(android.view.WindowInsets.Type.ime()).bottom > 0;
        }
        return true;
    }

    /**
     * Restaura foco/selección/teclado DESPUÉS del traversal (post): el show
     * sincrono tras addView se pierde porque la InputConnection aun no
     * existe. Si ya hay otro foco (p. ej. avance OTP), no se roba.
     */
    static void restoreFocusPosted(ViewGroup root, FocusSnapshot snap) {
        if (snap == null || snap.view == null) return;
        snap.view.post(() -> {
            if (!snap.view.isAttachedToWindow()) return;
            if (root.findFocus() != null) return;
            if (!snap.view.requestFocus()) return;
            if (snap.view instanceof android.widget.EditText et) {
                int len = et.getText().length();
                int s = Math.max(0, Math.min(snap.selStart, len));
                int e = Math.max(s, Math.min(snap.selEnd, len));
                et.setSelection(s, e);
                if (snap.imeOpen) showImeForced(snap.view, false);
            }
        });
    }

    private static void showImeForced(View v, boolean retry) {
        android.view.inputmethod.InputMethodManager imm =
            (android.view.inputmethod.InputMethodManager)
                v.getContext().getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
        if (imm == null) return;
        if (android.os.Build.VERSION.SDK_INT >= 26) imm.restartInput(v);
        boolean shown = imm.showSoftInput(v,
            android.view.inputmethod.InputMethodManager.SHOW_FORCED);
        if (!retry && (!shown || !imm.isActive(v))) {
            v.postDelayed(() -> showImeForced(v, true), 80);
        }
    }

    private View cachedView(Component node, java.util.function.Supplier<View> factory) {
        synchronized (viewCache) {
            View existing = viewCache.get(node);
            if (existing != null) {
                ViewGroup parent = existing.getParent() instanceof ViewGroup p ? p : null;
                if (parent != null && !existing.isAttachedToWindow()) {
                    // Ya reclamada en ESTE pase de render (padre nuevo aun sin
                    // acoplar a la ventana): no robarla, crear otra sin cachear.
                    return factory.get();
                }
                if (parent != null) parent.removeView(existing);
                return existing;
            }
            View created = factory.get();
            viewCache.put(node, created);
            return created;
        }
    }

    public AndroidRenderer(Context ctx) {
        this.ctx = ctx;
        this.styleApplier = new StyleApplier(ctx);
    }

    public View render(Component c) {
        return switch (c) {

            // ============ WRAPPERS ============
            case StyledNode(Component child, Style style) -> {
                View inner = render(child);
                styleApplier.apply(inner, style);
                yield inner;
            }
            case ClickableNode(Component child, Runnable action) -> {
                View inner = render(child);
                if (action != null) inner.setOnClickListener(v -> action.run());
                yield inner;
            }
            case LongPressNode(Component child, Runnable action) -> {
                View inner = render(child);
                if (action != null) inner.setOnLongClickListener(v -> { action.run(); return true; });
                yield inner;
            }
            case DisabledNode(Component child, boolean isDisabled) -> {
                View inner = render(child);
                applyDisabled(inner, isDisabled);
                yield inner;
            }
            case ContentDescriptionNode(Component child, String label) -> {
                View inner = render(child);
                inner.setContentDescription(label);
                yield inner;
            }
            case AnimNode(Component child, AnimKind kind, long durationMs) -> {
                View inner = render(child);
                applyAnim(inner, kind, durationMs);
                yield inner;
            }
            case RippleNode(Component child, Color color) -> {
                View inner = render(child);
                applyRipple(inner, color);
                yield inner;
            }
            case AnimatedVisibilityNode(boolean visible, Component child) -> {
                View inner = render(child);
                if (!visible) {
                    inner.setVisibility(View.GONE);
                } else {
                    applyAnim(inner, AnimKind.FADE, 200);
                }
                yield inner;
            }
            case AnimatedCrossfadeNode(Component first, Component second, boolean showFirst) -> {
                FrameLayout f = new FrameLayout(ctx);
                f.addView(render(showFirst ? first : second));
                View inner = f.getChildAt(0);
                applyAnim(inner, AnimKind.FADE, 300);
                yield f;
            }

            // ============ LAYOUT ============
            case ColumnNode(List<Component> children) -> {
                LinearLayout l = vertical();
                for (Component child : children) addToLinear(l, child, true);
                yield l;
            }
            case RowNode(List<Component> children) -> {
                LinearLayout l = horizontal();
                for (Component child : children) addToLinear(l, child, false);
                yield l;
            }
            case StackNode(List<Component> children) -> {
                FrameLayout f = new FrameLayout(ctx);
                f.setClipChildren(false);
                for (Component child : children) {
                    // Positioned se busca desenvuelto wrappers decoradores
                    // (style/padding/onClick/longPress/disabled/animaciones):
                    // Positioned(...).onClick(...) ancla igual que pelado.
                    Component cursor = child;
                    java.util.ArrayList<Component> wrappers = new java.util.ArrayList<>();
                    while (true) {
                        if (cursor instanceof StyledNode sn) { wrappers.add(sn); cursor = sn.child(); }
                        else if (cursor instanceof ClickableNode cn) { wrappers.add(cn); cursor = cn.child(); }
                        else if (cursor instanceof LongPressNode lp) { wrappers.add(lp); cursor = lp.child(); }
                        else if (cursor instanceof DisabledNode dn) { wrappers.add(dn); cursor = dn.child(); }
                        else if (cursor instanceof AnimNode an) { wrappers.add(an); cursor = an.child(); }
                        else if (cursor instanceof ContentDescriptionNode cd) { wrappers.add(cd); cursor = cd.child(); }
                        else if (cursor instanceof RippleNode rn) { wrappers.add(rn); cursor = rn.child(); }
                        else break;
                    }
                    if (cursor instanceof PositionedNode pn) {
                        View v = render(pn.child());
                        for (int i = wrappers.size() - 1; i >= 0; i--) applyWrapper(wrappers.get(i), v);
                        // Tamano/margenes propios del hijo (tras wrappers) como base;
                        // los margenes del ancla se SUMAN a los del hijo.
                        int baseW = ViewGroup.LayoutParams.WRAP_CONTENT;
                        int baseH = ViewGroup.LayoutParams.WRAP_CONTENT;
                        int mL = 0, mT = 0, mR = 0, mB = 0;
                        if (v.getLayoutParams() instanceof ViewGroup.MarginLayoutParams mlp) {
                            baseW = mlp.width; baseH = mlp.height;
                            mL = mlp.leftMargin; mT = mlp.topMargin;
                            mR = mlp.rightMargin; mB = mlp.bottomMargin;
                        }
                        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(baseW, baseH);
                        int gravity = 0;
                        if (pn.left() != null && pn.right() != null) {
                            lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
                            lp.leftMargin = mL + dp(pn.left()); lp.rightMargin = mR + dp(pn.right());
                            gravity |= Gravity.START;
                        } else if (pn.right() != null) {
                            gravity |= Gravity.END;
                            lp.leftMargin = mL; lp.rightMargin = mR + dp(pn.right());
                        } else {
                            gravity |= Gravity.START;
                            lp.leftMargin = mL + (pn.left() != null ? dp(pn.left()) : 0);
                            lp.rightMargin = mR;
                        }
                        if (pn.top() != null && pn.bottom() != null) {
                            lp.height = ViewGroup.LayoutParams.MATCH_PARENT;
                            lp.topMargin = mT + dp(pn.top()); lp.bottomMargin = mB + dp(pn.bottom());
                            gravity |= Gravity.TOP;
                        } else if (pn.bottom() != null) {
                            gravity |= Gravity.BOTTOM;
                            lp.topMargin = mT; lp.bottomMargin = mB + dp(pn.bottom());
                        } else {
                            gravity |= Gravity.TOP;
                            lp.topMargin = mT + (pn.top() != null ? dp(pn.top()) : 0);
                            lp.bottomMargin = mB;
                        }
                        lp.gravity = gravity;
                        f.addView(v, lp);
                    } else {
                        f.addView(render(child));
                    }
                }
                yield f;
            }
            case AlignNode(Component alignChild, double alignX, double alignY,
                          Double widthFactor, Double heightFactor) -> {
                AlignLayout al = new AlignLayout(ctx, alignX, alignY, widthFactor, heightFactor);
                al.setClipChildren(false);
                // Sin LayoutParams explicitos: se conserva el del hijo (tamano/margenes).
                al.addView(render(alignChild));
                yield al;
            }
            case PositionedNode(Component posChild, Double posLeft, Double posTop,
                               Double posRight, Double posBottom) -> {
                // Fuera de un Stack los anclajes no aplican: se renderiza el hijo.
                yield render(posChild);
            }
            case WrapNode(List<Component> children) -> {
                // Flujo real: filas que saltan de linea al llegar al ancho (FlowLayout).
                FlowLayout fl = new FlowLayout(ctx);
                fl.setClipChildren(false);
                for (Component child : children) {
                    View v = render(child);
                    // Conservar tamanos exactos ya puestos (p. ej. Gap): si se
                    // pierden, una vista vacia en AT_MOST se mide a ancho
                    // completo y rompe cada linea.
                    ViewGroup.LayoutParams existing = v.getLayoutParams();
                    int w = existing != null && existing.width > 0
                        ? existing.width : ViewGroup.LayoutParams.WRAP_CONTENT;
                    int h = existing != null && existing.height > 0
                        ? existing.height : ViewGroup.LayoutParams.WRAP_CONTENT;
                    fl.addView(v, new FlowLayout.MarginLayoutParams(w, h));
                }
                yield fl;
            }
            case CenterNode(Component child) -> {
                FrameLayout f = new FrameLayout(ctx);
                View v = render(child);
                if (v instanceof LinearLayout ll) {
                    // Un Column/Row con WRAP dentro de FrameLayout colapsa al medir
                    // (LinearLayout AT_MOST estrangula a sus hijos TextView en esta
                    // combinacion). Mejor: el layout ocupa todo el eje cruzado y
                    // centra a sus hijos con gravedad.
                    if (ll.getOrientation() == LinearLayout.VERTICAL) {
                        ll.setGravity(Gravity.CENTER_HORIZONTAL);
                        f.addView(v, new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
                    } else {
                        ll.setGravity(Gravity.CENTER_VERTICAL);
                        f.addView(v, new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            ViewGroup.LayoutParams.MATCH_PARENT, Gravity.CENTER));
                    }
                } else {
                    f.addView(v, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
                }
                yield f;
            }
            case ExpandedNode(Component child, int flex) -> {
                // Fallback si no es hijo directo de Row/Column (Row/Column asignan params correctos).
                View v = render(child);
                v.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, flex));
                yield v;
            }
            case GapNode(double dp) -> {
                View v = new View(ctx);
                int px = dp(dp);
                v.setLayoutParams(new LinearLayout.LayoutParams(px, px));
                yield v;
            }
            case DividerNode() -> {
                View v = new View(ctx);
                v.setBackgroundColor(android.graphics.Color.parseColor("#E0E0E0"));
                v.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));
                yield v;
            }
            case SpacerNode() -> {
                View v = new View(ctx);
                v.setLayoutParams(new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.MATCH_PARENT, 1));
                yield v;
            }

            // ============ TEXTO ============
            case DisplayNode(String text, Color color) -> textView(text, color, 48, true);
            case HeadingNode(String text, Color color) -> textView(text, color, 28, true);
            case SubheadingNode(String text) -> textView(text, null, 18, true);
            case BodyNode(String text) -> textView(text, null, 16, false);
            case CaptionNode(String text) -> textView(text, Colors.GRAY, 12, false);
            case LabelNode(String text) -> textView(text, null, 16, true);

            // ============ BOTONES ============
            case PrimaryButtonNode(String label, Runnable action) -> filledButton(label, Colors.INDIGO.toArgb(), action);
            case DangerButtonNode(String label, Runnable action)  -> filledButton(label, Colors.RED.toArgb(), action);
            case SuccessButtonNode(String label, Runnable action) -> filledButton(label, Colors.GREEN.toArgb(), action);
            case GhostButtonNode(String label, Runnable action) -> {
                Button b = new Button(ctx);
                b.setAllCaps(false); // respetar el texto tal cual lo escribe el dev (sin gritar)
                b.setText(label);
                b.setBackgroundColor(android.graphics.Color.TRANSPARENT);
                b.setTextColor(Colors.INDIGO.toArgb());
                if (action != null) b.setOnClickListener(v -> action.run());
                yield b;
            }
            case IconButtonNode(int iconRes, Runnable action, Glyph glyph) -> {
                if (glyph != null) {
                    FrameLayout cell = new FrameLayout(ctx);
                    cell.setLayoutParams(new LinearLayout.LayoutParams(dp(48), dp(48)));
                    GlyphView gv = new GlyphView(ctx, glyph, glyphDefaultColor());
                    gv.setMinimumWidth(dp(24));
                    gv.setMinimumHeight(dp(24));
                    cell.addView(gv, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
                    if (action != null) cell.setOnClickListener(v -> action.run());
                    yield cell;
                }
                ImageButton b = new ImageButton(ctx);
                b.setImageResource(iconRes);
                b.setBackgroundColor(android.graphics.Color.TRANSPARENT);
                b.setLayoutParams(new LinearLayout.LayoutParams(dp(48), dp(48)));
                if (action != null) b.setOnClickListener(v -> action.run());
                yield b;
            }
            case FabNode(int iconRes, Runnable action, Glyph glyph) -> {
                if (glyph != null) {
                    FrameLayout cell = new FrameLayout(ctx);
                    android.graphics.drawable.GradientDrawable circle = new android.graphics.drawable.GradientDrawable();
                    circle.setShape(android.graphics.drawable.GradientDrawable.OVAL);
                    circle.setColor(Colors.INDIGO.toArgb());
                    cell.setBackground(circle);
                    cell.setElevation(dp(8));
                    cell.setLayoutParams(new LinearLayout.LayoutParams(dp(56), dp(56)));
                    GlyphView gv = new GlyphView(ctx, glyph, android.graphics.Color.WHITE);
                    gv.setMinimumWidth(dp(26));
                    gv.setMinimumHeight(dp(26));
                    cell.addView(gv, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
                    if (action != null) cell.setOnClickListener(v -> action.run());
                    yield cell;
                }
                ImageButton b = new ImageButton(ctx);
                b.setImageResource(iconRes);
                android.graphics.drawable.GradientDrawable circle = new android.graphics.drawable.GradientDrawable();
                circle.setShape(android.graphics.drawable.GradientDrawable.OVAL);
                circle.setColor(Colors.INDIGO.toArgb());
                b.setBackground(circle);
                b.setPadding(dp(14), dp(14), dp(14), dp(14));
                b.setLayoutParams(new LinearLayout.LayoutParams(dp(56), dp(56)));
                if (action != null) b.setOnClickListener(v -> action.run());
                yield b;
            }
            case ChipNode(String label, Runnable onClose) -> {
                LinearLayout row = horizontal();
                row.setGravity(Gravity.CENTER_VERTICAL);
                TextView t = new TextView(ctx);
                t.setText(label);
                t.setTextSize(14);
                row.addView(t);
                if (onClose != null) {
                    TextView x = new TextView(ctx);
                    x.setText("×");
                    x.setTextSize(16);
                    x.setPadding(dp(8), 0, 0, 0);
                    x.setOnClickListener(v -> onClose.run());
                    row.addView(x);
                }
                yield row;
            }

            // ============ CONTENEDORES ============
            case ScreenNode(Component header, Component body) -> {
                LinearLayout l = vertical();
                View headerView = render(header);
                // Elevacion de AppBar: la cabecera se compone siempre por
                // encima del scroll (sin esto, durante flings el contenido
                // elevado puede taparla y "desaparece" a ratos).
                headerView.setElevation(dp(4));
                l.addView(headerView);
                View b = render(body);
                b.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
                l.addView(b);
                yield l;
            }
            case HeaderNode(String title, Component leading, List<Component> actions) -> {
                if (leading == null && actions.isEmpty()) {
                    Toolbar tb = new Toolbar(ctx);
                    tb.setTitle(title);
                    tb.setBackgroundColor(Colors.INDIGO.toArgb());
                    tb.setTitleTextColor(android.graphics.Color.WHITE);
                    // Sin listener propio: el inset superior lo aplica AndroidHost
                    // al contenedor raiz (safe area unica para todo el contenido).
                    yield tb;
                }
                // Con slots NO se usan vistas custom del Toolbar (el leading
                // salia tras el titulo y las acciones invertidas): fila propia
                // [leading | titulo Expanded | acciones en orden], glifos
                // tintados de blanco para leerse sobre el fondo de la barra.
                LinearLayout row = horizontal();
                row.setBackgroundColor(Colors.INDIGO.toArgb());
                if (leading != null) {
                    View lv = render(leading);
                    tintHeaderIcons(lv);
                    row.addView(lv);
                }
                TextView titleView = textView(title, Colors.WHITE, 18, true);
                titleView.setSingleLine(true);
                titleView.setEllipsize(android.text.TextUtils.TruncateAt.END);
                LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
                titleLp.gravity = Gravity.CENTER_VERTICAL;
                if (leading != null) titleLp.leftMargin = dp(8);
                row.addView(titleView, titleLp);
                for (Component action : actions) {
                    View av = render(action);
                    tintHeaderIcons(av);
                    row.addView(av);
                }
                yield row;
            }
            case CardNode(List<Component> children) -> {
                FrameLayout card = new FrameLayout(ctx);
                card.setClipChildren(false);
                LinearLayout inner = vertical();
                for (Component child : children) inner.addView(render(child));
                card.addView(inner, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                yield card;
            }
            case ItemNode(int iconRes, String title, String subtitle, Runnable action, Glyph glyph) -> {
                LinearLayout row = horizontal();
                row.setGravity(Gravity.CENTER_VERTICAL);
                View icon = iconView(iconRes, glyph, dp(24), glyph != null ? glyphDefaultColor() : 0);
                LinearLayout col = vertical();
                col.setPadding(dp(16), 0, 0, 0);
                TextView t = new TextView(ctx);
                t.setText(title); t.setTextSize(16); t.setTypeface(null, Typeface.BOLD);
                Integer itemColor = bodyTextColor();
                if (itemColor != null) t.setTextColor(itemColor);
                TextView s = new TextView(ctx);
                s.setText(subtitle); s.setTextSize(12); s.setTextColor(Colors.GRAY.toArgb());
                col.addView(t); col.addView(s);
                row.addView(icon); row.addView(col);
                if (action != null) row.setOnClickListener(v -> action.run());
                yield row;
            }
            case ListNode(List<Component> children) -> {
                LinearLayout l = vertical();
                for (Component child : children) l.addView(render(child));
                ScrollView sv = new ScrollView(ctx);
                sv.addView(l);
                yield sv;
            }
            case LazyListNode(List<?> items, java.util.function.Function<Object, Component> rendererFn) -> {
                // Virtualizada: solo se miden/dibujan los items visibles (VirtualListView).
                ScrollView sv = new ScrollView(ctx);
                VirtualListView vll = new VirtualListView(ctx, items.size(),
                    index -> render(rendererFn.apply(items.get(index))));
                sv.addView(vll, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                yield sv;
            }
            case GridNode(int columns, List<Component> children) -> {
                LinearLayout grid = vertical();
                List<Component> rowChildren = new ArrayList<>();
                for (Component child : children) {
                    rowChildren.add(child);
                    if (rowChildren.size() == columns) { addGridRow(grid, rowChildren); rowChildren = new ArrayList<>(); }
                }
                if (!rowChildren.isEmpty()) addGridRow(grid, rowChildren);
                ScrollView sv = new ScrollView(ctx);
                sv.addView(grid);
                yield sv;
            }
            case ScrollNode(Component child) -> {
                ScrollView sv = new ScrollView(ctx);
                sv.addView(render(child));
                yield sv;
            }
            case ScrollHorizontalNode(Component child) -> {
                HorizontalScrollView hsv = new HorizontalScrollView(ctx);
                hsv.addView(render(child));
                yield hsv;
            }
            case SectionNode(String title, List<Component> children) -> {
                LinearLayout l = vertical();
                TextView t = textView(title, null, 18, true);
                l.addView(t);
                for (Component child : children) l.addView(render(child));
                yield l;
            }
            case BadgeNode(Component child, String label) -> {
                FrameLayout f = new FrameLayout(ctx);
                f.addView(render(child));
                TextView badge = new TextView(ctx);
                badge.setText(label);
                badge.setTextSize(10);
                badge.setTextColor(android.graphics.Color.WHITE);
                android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
                bg.setShape(android.graphics.drawable.GradientDrawable.OVAL);
                bg.setColor(Colors.RED.toArgb());
                badge.setBackground(bg);
                badge.setPadding(dp(6), dp(1), dp(6), dp(1));
                badge.setGravity(Gravity.CENTER);
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.END);
                f.addView(badge, lp);
                yield f;
            }
            case AvatarNode(String url, int iconRes, double sizeDp, Glyph glyph) -> {
                if (glyph != null && url == null) {
                    int glyphSize = dp(sizeDp > 0 ? sizeDp : 48);
                    FrameLayout avatarCell = new FrameLayout(ctx);
                    avatarCell.setLayoutParams(new LinearLayout.LayoutParams(glyphSize, glyphSize));
                    avatarCell.setBackground(ovalBackground(Colors.GRAY_LIGHT.toArgb()));
                    GlyphView gv = new GlyphView(ctx, glyph, glyphDefaultColor());
                    int inner = (int) (glyphSize * 0.55);
                    gv.setMinimumWidth(inner);
                    gv.setMinimumHeight(inner);
                    avatarCell.addView(gv, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
                    yield avatarCell;
                }
                int avatarSize = dp(sizeDp > 0 ? sizeDp : 48);
                if (url != null && !url.isBlank()) {
                    // Avatar con imagen (red o asset): celda circular con
                    // placeholder de persona; la foto llena recortada en ovalo.
                    // Antes solo se intentaba asset y las URL quedaban en un
                    // icono de tarjeta diminuto.
                    FrameLayout cell = new FrameLayout(ctx);
                    cell.setLayoutParams(new LinearLayout.LayoutParams(avatarSize, avatarSize));
                    cell.setBackground(ovalBackground(Colors.GRAY_LIGHT.toArgb()));
                    GlyphView placeholder = new GlyphView(ctx, Glyph.PERSON, 0xFF757575);
                    int inner = (int) (avatarSize * 0.55);
                    placeholder.setMinimumWidth(inner);
                    placeholder.setMinimumHeight(inner);
                    cell.addView(placeholder, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                        Gravity.CENTER));
                    ImageView photo = new ImageView(ctx);
                    photo.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    if (android.os.Build.VERSION.SDK_INT >= 21) {
                        photo.setOutlineProvider(new android.view.ViewOutlineProvider() {
                            @Override public void getOutline(View v, android.graphics.Outline o) {
                                o.setOval(0, 0, v.getWidth(), v.getHeight());
                            }
                        });
                        photo.setClipToOutline(true);
                    }
                    cell.addView(photo, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                    if (url.startsWith("http://") || url.startsWith("https://")) {
                        ImageLoader.loadInto(ctx, photo, url, true);
                    } else {
                        tryLoadAsset(photo, url);
                    }
                    yield cell;
                }
                ImageView iv = new ImageView(ctx);
                if (url != null && tryLoadAsset(iv, url)) {
                    // imagen de asset cargada a sangre completa
                } else if (iconRes != 0) {
                    iv.setImageResource(iconRes);
                    // Icono con aire dentro del circulo (si no, toca los bordes y se ve tosco)
                    int pad = (int) (avatarSize * 0.22);
                    iv.setPadding(pad, pad, pad, pad);
                    iv.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
                } else {
                    iv.setImageResource(android.R.drawable.sym_contact_card);
                    int pad = (int) (avatarSize * 0.22);
                    iv.setPadding(pad, pad, pad, pad);
                    iv.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
                }
                android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
                bg.setShape(android.graphics.drawable.GradientDrawable.OVAL);
                bg.setColor(Colors.GRAY_LIGHT.toArgb());
                iv.setBackground(bg);
                iv.setLayoutParams(new LinearLayout.LayoutParams(avatarSize, avatarSize));
                yield iv;
            }
            case TabsNode(List<Tab> tabs, State<Integer> selected, boolean bottomBar) -> renderTabs(tabs, selected, bottomBar);
            case DrawerNode(List<Component> children) -> {
                // MVP: columna (sin gesto lateral todavia; ver docs/diseno.md).
                LinearLayout l = vertical();
                for (Component child : children) l.addView(render(child));
                yield l;
            }
            case EmptyStateNode(int iconRes, String title, String subtitle, Component action, Glyph glyph) -> {
                LinearLayout l = vertical();
                l.setGravity(Gravity.CENTER_HORIZONTAL);
                l.setPadding(dp(24), dp(24), dp(24), dp(24));
                l.addView(iconView(iconRes, glyph, dp(80), Color.rgba(63, 81, 181, 77).toArgb()));
                TextView t = textView(title, null, 18, true); t.setGravity(Gravity.CENTER); l.addView(t);
                TextView s = textView(subtitle, Colors.GRAY, 14, false); s.setGravity(Gravity.CENTER); l.addView(s);
                if (action != null) l.addView(render(action));
                yield l;
            }

            // ============ INPUT ============
            // Campos cacheados: la misma instancia entre rebuilds conserva
            // foco, cursor y teclado (sin esto, cada tecla recreaba el
            // EditText y el teclado se cerraba a la primera letra).
            case FieldNode(String placeholder, State<String> state) -> cachedView(c, () -> {
                EditText e = new EditText(ctx);
                e.setHint(placeholder);
                polishField(e);
                bindText(e, state);
                return e;
            });
            case PasswordNode(String placeholder, State<String> state) -> cachedView(c, () -> {
                EditText e = new EditText(ctx);
                e.setHint(placeholder);
                e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                polishField(e);
                bindText(e, state);
                return e;
            });
            case FieldNumberNode(String placeholder, State<String> state) -> cachedView(c, () -> {
                EditText e = new EditText(ctx);
                e.setHint(placeholder);
                e.setInputType(InputType.TYPE_CLASS_NUMBER);
                polishField(e);
                bindText(e, state);
                return e;
            });
            case TextAreaNode(String placeholder, State<String> state) -> cachedView(c, () -> {
                EditText e = new EditText(ctx);
                e.setHint(placeholder);
                e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
                e.setMinLines(3);
                e.setGravity(Gravity.TOP | Gravity.START);
                bindText(e, state);
                return e;
            });
            case CheckNode(String label, State<Boolean> state) -> {
                CheckBox cb = new CheckBox(ctx);
                cb.setText(label);
                Integer cbColor = bodyTextColor();
                if (cbColor != null) cb.setTextColor(cbColor);
                cb.setChecked(Boolean.TRUE.equals(state.get()));
                boolean[] updating = {false};
                state.observe(() -> { updating[0] = true; cb.setChecked(Boolean.TRUE.equals(state.get())); updating[0] = false; });
                cb.setOnCheckedChangeListener((v, checked) -> { if (!updating[0]) state.set(checked); });
                yield cb;
            }
            case ToggleNode(String label, State<Boolean> state) -> {
                Switch sw = new Switch(ctx);
                // Thumb/track propios: el del tema dibujaba un circulo turquesa
                // mayor que la pista en oscuro (aspecto de doble blob).
                if (android.os.Build.VERSION.SDK_INT >= 23) {
                    int[][] states = {{android.R.attr.state_checked}, {}};
                    int trackOff = isDarkTheme() ? 0xFF3D3D52 : 0xFFE0E0E0;
                    sw.setTrackTintList(new android.content.res.ColorStateList(states,
                        new int[]{0xCC009688, trackOff}));
                    int thumbOff = isDarkTheme() ? 0xFF8A8A9E : 0xFFBDBDBD;
                    sw.setThumbTintList(new android.content.res.ColorStateList(states,
                        new int[]{0xFFFFFFFF, thumbOff}));
                }
                sw.setText(label);
                Integer swColor = bodyTextColor();
                if (swColor != null) sw.setTextColor(swColor);
                sw.setChecked(Boolean.TRUE.equals(state.get()));
                boolean[] updating = {false};
                state.observe(() -> { updating[0] = true; sw.setChecked(Boolean.TRUE.equals(state.get())); updating[0] = false; });
                sw.setOnCheckedChangeListener((v, checked) -> { if (!updating[0]) state.set(checked); });
                yield sw;
            }
            case SliderNode(double min, double max, double step, State<Double> state) -> renderSlider(min, max, step, state);
            case RadioNode(String label, State<Object> state, Object value) -> {
                RadioButton rb = new RadioButton(ctx);
                rb.setText(label);
                Integer radioColor = bodyTextColor();
                if (radioColor != null) rb.setTextColor(radioColor);
                rb.setChecked(Objects.equals(state.get(), value));
                state.observe(() -> rb.setChecked(Objects.equals(state.get(), value)));
                rb.setOnClickListener(v -> state.set(value));
                yield rb;
            }
            case DropdownNode(String placeholder, List<String> options, State<String> state) -> {
                List<String> items = new ArrayList<>(options);
                if (state == null && placeholder != null && !placeholder.isBlank()) items.add(0, placeholder);
                Spinner sp = new Spinner(ctx);
                final Integer dropdownColor = bodyTextColor();
                ArrayAdapter<String> adapter = new ArrayAdapter<String>(ctx, android.R.layout.simple_spinner_item, items) {
                    @Override public View getView(int position, View convertView, ViewGroup parent) {
                        View v = super.getView(position, convertView, parent);
                        if (dropdownColor != null && v instanceof TextView tv) tv.setTextColor(dropdownColor);
                        return v;
                    }
                    @Override public View getDropDownView(int position, View convertView, ViewGroup parent) {
                        View v = super.getDropDownView(position, convertView, parent);
                        if (dropdownColor != null && v instanceof TextView tv) tv.setTextColor(dropdownColor);
                        return v;
                    }
                };
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                sp.setAdapter(adapter);
                if (state != null && state.get() != null) {
                    int idx = items.indexOf(state.get());
                    if (idx >= 0) sp.setSelection(idx);
                }
                if (state != null) {
                    sp.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
                        @Override public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                            state.set(items.get(position));
                        }
                        @Override public void onNothingSelected(android.widget.AdapterView<?> parent) { }
                    });
                }
                yield sp;
            }
            case DatePickerNode(State<String> state) -> {
                Button b = new Button(ctx);
                Runnable refresh = () -> b.setText(state.get() == null || state.get().isBlank() ? "Seleccionar fecha" : state.get());
                refresh.run();
                state.observe(refresh);
                b.setOnClickListener(v -> {
                    Calendar cal = parseIsoDate(state.get());
                    new DatePickerDialog(ctx, (view, year, month, dayOfMonth) ->
                        state.set(String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth)),
                        cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
                });
                yield b;
            }
            case TimePickerNode(State<String> state) -> {
                Button b = new Button(ctx);
                Runnable refresh = () -> b.setText(state.get() == null || state.get().isBlank() ? "Seleccionar hora" : state.get());
                refresh.run();
                state.observe(refresh);
                b.setOnClickListener(v -> {
                    int[] hm = parseHm(state.get());
                    new TimePickerDialog(ctx, (view, hourOfDay, minute) ->
                        state.set(String.format("%02d:%02d", hourOfDay, minute)), hm[0], hm[1], true).show();
                });
                yield b;
            }
            case SearchBarNode(String placeholder, java.util.function.Consumer<String> onQuery) -> {
                searchLatest.put(placeholder, onQuery);
                yield cachedView(c, () -> {
                EditText e = new EditText(ctx);
                e.setHint(placeholder);
                e.setCompoundDrawablesWithIntrinsicBounds(android.R.drawable.ic_menu_search, 0, 0, 0);
                e.setBackground(pillBackground(Color.hex("#F5F5F5").toArgb()));
                e.setPadding(dp(16), dp(10), dp(16), dp(10));
                Handler handler = new Handler(Looper.getMainLooper());
                Runnable[] pending = {null};
                e.addTextChangedListener(new TextWatcher() {
                    @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
                    @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
                    @Override public void afterTextChanged(Editable s) {
                        if (pending[0] != null) handler.removeCallbacks(pending[0]);
                        String query = s.toString();
                        pending[0] = () -> {
                            java.util.function.Consumer<String> cur = searchLatest.get(placeholder);
                            if (cur != null) {
                                beginEcho();
                                try { cur.accept(query); } finally { endEcho(); }
                            }
                        };
                        handler.postDelayed(pending[0], 300);
                    }
                });
                return e;
                });
            }

            // ============ MEDIA ============
            case ImageNode(String url, ImageFit fit) -> {
                ImageView iv = new ImageView(ctx);
                loadImage(iv, url, fit);
                yield iv;
            }
            case IconNode(int iconRes, double sizeDp, Glyph glyph, Color color) -> {
                int tint = color != null ? color.toArgb() : (glyph != null ? glyphDefaultColor() : 0);
                yield iconView(iconRes, glyph, dp(sizeDp), tint);
            }
            case SvgNode(String asset) -> {
                // MVP: placeholder textual (rasterizador SVG = siguiente iteracion).
                TextView tv = textView("[SVG: " + asset + "]", Colors.GRAY, 12, false);
                yield tv;
            }
            case VideoNode(String url) -> {
                // VideoPlayerView (TextureView): sin MediaController del sistema
                // (su PopupWindow se anclaba mal en listas, tapando el contenido,
                // y duplicaba los controles de la app) y con loop que retiene el
                // ultimo frame en vez del destello negro de VideoView al re-seek.
                // Wrapper con recorte: el transform de center-crop dibuja el
                // quad fuera de los bounds y los padres (clipChildren=false por
                // las sombras) lo dejaban sangrar sobre vecinos.
                yield cachedView(c, () -> {
                    FrameLayout wrap = new FrameLayout(ctx);
                    wrap.addView(new VideoPlayerView(ctx, url), new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                    return wrap;
                });
            }

            // ============ FEEDBACK DECLARATIVO ============
            case LoadingNode(String message) -> {
                LinearLayout l = vertical();
                l.setGravity(Gravity.CENTER);
                ProgressBar spinner = new ProgressBar(ctx);
                spinner.setLayoutParams(new LinearLayout.LayoutParams(dp(32), dp(32)));
                if (android.os.Build.VERSION.SDK_INT >= 21) {
                    spinner.setIndeterminateTintList(android.content.res.ColorStateList.valueOf(Colors.INDIGO.toArgb()));
                }
                l.addView(spinner);
                if (message != null && !message.isBlank()) {
                    TextView t = textView(message, Colors.GRAY, 14, false);
                    t.setGravity(Gravity.CENTER);
                    l.addView(t);
                }
                yield l;
            }
            case ProgressBarNode(double progress) -> {
                ProgressBar pb = new ProgressBar(ctx, null, android.R.attr.progressBarStyleHorizontal);
                pb.setMax(100);
                pb.setProgress((int) Math.round(Math.max(0.0, Math.min(1.0, progress)) * 100));
                if (android.os.Build.VERSION.SDK_INT >= 21) {
                    pb.setProgressTintList(android.content.res.ColorStateList.valueOf(Colors.INDIGO.toArgb()));
                    pb.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.hex("#EEEEEE").toArgb()));
                }
                pb.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(8)));
                yield pb;
            }
            case PullToRefreshNode(Component child, Runnable onRefresh) -> {
                // MVP: el gesto requiere SwipeRefreshLayout (androidx); se renderiza el hijo.
                yield render(child);
            }

            // ============ PREMIUM ============
            case PillNode(String label, Color color) -> {
                Color baseColor = color != null ? color : Colors.INDIGO;
                if (isDarkTheme()) baseColor = lighten(baseColor, 0.35);
                TextView tv = new TextView(ctx);
                tv.setText(label);
                tv.setTextSize(14);
                tv.setTextColor(baseColor.toArgb());
                tv.setBackground(pillBackground(withAlpha(baseColor, 38)));
                tv.setPadding(dp(12), dp(6), dp(12), dp(6));
                yield tv;
            }
            case TrendNode(String text, boolean positive) -> {
                TextView tv = new TextView(ctx);
                tv.setText((positive ? "▲ " : "▼ ") + text);
                tv.setTextSize(14);
                tv.setTypeface(null, Typeface.BOLD);
                tv.setTextColor(positive ? Color.hex("#2E7D32").toArgb() : Color.hex("#C62828").toArgb());
                yield tv;
            }
            case FabExtendedNode(int iconRes, String label, Runnable action, Glyph glyph) -> {
                LinearLayout row = horizontal();
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setBackground(pillBackground(Colors.INDIGO.toArgb()));
                row.setElevation(dp(8));
                row.setPadding(dp(16), dp(12), dp(20), dp(12));
                View icon = iconView(iconRes, glyph, dp(24), android.graphics.Color.WHITE);
                TextView t = new TextView(ctx);
                t.setText(label);
                t.setTextColor(android.graphics.Color.WHITE);
                t.setTextSize(16);
                t.setTypeface(null, Typeface.BOLD);
                t.setPadding(dp(8), 0, 0, 0);
                row.addView(icon);
                row.addView(t);
                if (action != null) row.setOnClickListener(v -> action.run());
                yield row;
            }
            case StatusDotNode(Color color) -> {
                View dot = new View(ctx);
                dot.setBackground(ovalBackground(color.toArgb()));
                dot.setLayoutParams(new LinearLayout.LayoutParams(dp(8), dp(8)));
                yield dot;
            }
            case GradientCardNode(List<Component> children, Gradient gradient) -> {
                FrameLayout card = new FrameLayout(ctx);
                card.setClipChildren(false);
                card.setBackground(gradientBackground(gradient, 16));
                LinearLayout inner = vertical();
                inner.setPadding(dp(16), dp(16), dp(16), dp(16));
                for (Component child : children) inner.addView(render(child));
                card.addView(inner, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                yield card;
            }
            case HeroNode(Component header, Component body, double heightDp) -> {
                FrameLayout f = new FrameLayout(ctx);
                f.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(heightDp)));
                f.addView(render(header), new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                View scrim = new View(ctx);
                android.graphics.drawable.GradientDrawable scrimBg = new android.graphics.drawable.GradientDrawable(
                    android.graphics.drawable.GradientDrawable.Orientation.BOTTOM_TOP,
                    new int[]{0x00000000, 0xAA000000});
                scrim.setBackground(scrimBg);
                scrim.setLayoutParams(new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(120), Gravity.BOTTOM));
                f.addView(scrim);
                View b = render(body);
                b.setPadding(dp(16), dp(16), dp(16), dp(16));
                f.addView(b, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));
                yield f;
            }
            case ErrorStateNode(int iconRes, String title, String subtitle, Runnable retryAction, Glyph glyph) -> {
                LinearLayout l = vertical();
                l.setGravity(Gravity.CENTER_HORIZONTAL);
                l.setPadding(dp(24), dp(24), dp(24), dp(24));
                l.addView(iconView(iconRes, glyph, dp(80), Color.rgba(198, 40, 40, 200).toArgb()));
                TextView t = textView(title, null, 18, true); t.setGravity(Gravity.CENTER); l.addView(t);
                TextView s = textView(subtitle, Colors.GRAY, 14, false); s.setGravity(Gravity.CENTER); l.addView(s);
                if (retryAction != null) {
                    l.addView(filledButton("Reintentar", Colors.RED.toArgb(), retryAction));
                }
                yield l;
            }
            case DrawerHeaderNode(String url, String name, String email) -> {
                FrameLayout f = new FrameLayout(ctx);
                f.setBackground(gradientBackground(colibriui.theme.Gradients.AURORA, 0));
                f.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(180)));
                LinearLayout col = vertical();
                col.setGravity(Gravity.BOTTOM);
                col.setPadding(dp(16), dp(16), dp(16), dp(16));
                col.addView(render(new AvatarNode(url, 0, 64, null)));
                TextView n = new TextView(ctx);
                n.setText(name);
                n.setTextColor(android.graphics.Color.WHITE);
                n.setTextSize(18);
                n.setTypeface(null, Typeface.BOLD);
                n.setPadding(0, dp(8), 0, 0);
                TextView e = new TextView(ctx);
                e.setText(email);
                e.setTextColor(Color.rgba(255, 255, 255, 220).toArgb());
                e.setTextSize(14);
                col.addView(n);
                col.addView(e);
                f.addView(col, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                yield f;
            }
            case BreadcrumbNode(List<String> path) -> {
                LinearLayout row = horizontal();
                row.setGravity(Gravity.CENTER_VERTICAL);
                for (int i = 0; i < path.size(); i++) {
                    TextView part = new TextView(ctx);
                    part.setText(path.get(i));
                    part.setTextSize(14);
                    boolean last = i == path.size() - 1;
                    part.setTextColor(last ? Color.hex("#212121").toArgb() : Colors.GRAY.toArgb());
                    if (last) part.setTypeface(null, Typeface.BOLD);
                    row.addView(part);
                    if (!last) {
                        TextView sep = new TextView(ctx);
                        sep.setText(" › ");
                        sep.setTextSize(14);
                        sep.setTextColor(Color.hex("#BDBDBD").toArgb());
                        row.addView(sep);
                    }
                }
                yield row;
            }
            case SegmentedNode(List<String> options, State<Integer> selected) -> renderSegmented(options, selected);
            case AccordionNode(String title, Component content, State<Boolean> expanded) -> renderAccordion(title, content, expanded);
            case ProgressRingNode(double progress, double sizeDp) -> {
                FrameLayout f = new FrameLayout(ctx);
                int size = dp(sizeDp > 0 ? sizeDp : 120);
                f.setLayoutParams(new LinearLayout.LayoutParams(size, size));
                // Si un padre WRAP (p. ej. Center) sobrescribe los params, el minimo conserva el tamano.
                f.setMinimumWidth(size);
                f.setMinimumHeight(size);
                ProgressRingView ring = new ProgressRingView(ctx,
                    (float) Math.max(0.0, Math.min(1.0, progress)),
                    Colors.INDIGO.toArgb(),
                    Color.hex(isDarkTheme() ? "#333333" : "#EEEEEE").toArgb());
                ring.setMinimumWidth(size);
                ring.setMinimumHeight(size);
                f.addView(ring, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
                TextView pct = new TextView(ctx);
                pct.setText(Math.round(Math.max(0.0, Math.min(1.0, progress)) * 100) + "%");
                pct.setTextSize(20);
                Integer pctColor = bodyTextColor();
                if (pctColor != null) pct.setTextColor(pctColor);
                pct.setTypeface(null, Typeface.BOLD);
                pct.setGravity(Gravity.CENTER);
                f.addView(pct, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
                yield f;
            }
            case RatingNode(int value, int max) -> {
                LinearLayout row = horizontal();
                for (int i = 1; i <= max; i++) {
                    TextView star = new TextView(ctx);
                    star.setText("★");
                    star.setTextSize(20);
                    star.setTextColor(i <= value ? Color.hex("#FFB800").toArgb() : Color.hex("#E0E0E0").toArgb());
                    row.addView(star);
                }
                yield row;
            }
            case RatingInputNode(State<Integer> state, int max) -> renderRatingInput(state, max);
            case SparklineNode(List<Double> values, Color color, double heightDp) -> {
                SparklineView sv = new SparklineView(ctx, values,
                    color != null ? color.toArgb() : Colors.INDIGO.toArgb());
                sv.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(heightDp > 0 ? heightDp : 48)));
                yield sv;
            }
            case SkeletonNode(double widthDp, double heightDp, double radiusDp) -> {
                View v = new View(ctx);
                android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
                bg.setShape(android.graphics.drawable.GradientDrawable.RECTANGLE);
                bg.setCornerRadius(dp(radiusDp > 0 ? radiusDp : 8));
                bg.setColor(Color.hex("#EEEEEE").toArgb());
                v.setBackground(bg);
                v.setLayoutParams(new LinearLayout.LayoutParams(
                    widthDp > 0 ? dp(widthDp) : ViewGroup.LayoutParams.MATCH_PARENT,
                    heightDp > 0 ? dp(heightDp) : ViewGroup.LayoutParams.MATCH_PARENT));
                android.animation.ValueAnimator pulse = android.animation.ValueAnimator.ofFloat(0.55f, 1f);
                pulse.setDuration(900);
                pulse.setRepeatCount(android.animation.ValueAnimator.INFINITE);
                pulse.setRepeatMode(android.animation.ValueAnimator.REVERSE);
                pulse.addUpdateListener(a -> v.setAlpha((Float) a.getAnimatedValue()));
                v.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                    @Override public void onViewAttachedToWindow(View view) { pulse.start(); }
                    @Override public void onViewDetachedFromWindow(View view) { pulse.cancel(); }
                });
                yield v;
            }
            case LoadingOverlayNode(Component child, State<Boolean> loading) -> {
                FrameLayout f = new FrameLayout(ctx);
                f.addView(render(child), new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                FrameLayout overlay = new FrameLayout(ctx);
                overlay.setBackgroundColor(0x66000000);
                ProgressBar spinner = new ProgressBar(ctx);
                if (android.os.Build.VERSION.SDK_INT >= 21) {
                    spinner.setIndeterminateTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.WHITE));
                }
                overlay.addView(spinner, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
                f.addView(overlay, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                Runnable paint = () -> overlay.setVisibility(
                    Boolean.TRUE.equals(loading.get()) ? View.VISIBLE : View.GONE);
                loading.observe(paint);
                paint.run();
                yield f;
            }
            case FieldIconNode(int iconRes, String placeholder, State<String> state) -> cachedView(c, () -> {
                EditText e = new EditText(ctx);
                e.setHint(placeholder);
                try {
                    android.graphics.drawable.Drawable d = ctx.getResources().getDrawable(iconRes, null);
                    if (d != null) {
                        d = d.mutate();
                        d.setBounds(0, 0, dp(20), dp(20));
                        e.setCompoundDrawables(d, null, null, null);
                        e.setCompoundDrawablePadding(dp(8));
                    }
                } catch (Exception ignored) { }
                polishField(e);
                bindText(e, state);
                return e;
            });
            case FieldOTPNode(int length, State<String> state) ->
                cachedView(c, () -> renderFieldOTP(length, state));
            case IconInCircleNode(int iconRes, Color color, double sizeDp, Glyph glyph) -> {
                Color baseColor = color != null ? color : Colors.INDIGO;
                if (isDarkTheme()) baseColor = lighten(baseColor, 0.35);
                int size = dp(sizeDp > 0 ? sizeDp : 40);
                FrameLayout f = new FrameLayout(ctx);
                f.setBackground(ovalBackground(withAlpha(baseColor, 38)));
                f.setLayoutParams(new LinearLayout.LayoutParams(size, size));
                int inner = (int) (size * 0.6);
                View icon = iconView(iconRes, glyph, inner, baseColor.toArgb());
                f.addView(icon, new FrameLayout.LayoutParams(inner, inner, Gravity.CENTER));
                yield f;
            }
            case ImageRoundedNode(String url, double radiusDp, double heightDp) -> {
                ImageView iv = new ImageView(ctx);
                iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                loadImage(iv, url);
                iv.setOutlineProvider(new android.view.ViewOutlineProvider() {
                    @Override public void getOutline(View view, android.graphics.Outline outline) {
                        outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dp(radiusDp));
                    }
                });
                iv.setClipToOutline(true);
                iv.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(heightDp > 0 ? heightDp : 180)));
                yield iv;
            }
            case VideoThumbnailNode(String url, String thumbnailUrl, Runnable onPlay) -> {
                FrameLayout f = new FrameLayout(ctx);
                f.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(180)));
                ImageView iv = new ImageView(ctx);
                iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                loadImage(iv, thumbnailUrl);
                f.addView(iv, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                View scrim = new View(ctx);
                scrim.setBackgroundColor(0x59000000);
                f.addView(scrim, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                TextView play = new TextView(ctx);
                play.setText("▶");
                play.setTextSize(22);
                play.setGravity(Gravity.CENTER);
                play.setTextColor(Colors.INDIGO.toArgb());
                play.setBackground(ovalBackground(android.graphics.Color.WHITE));
                play.setElevation(dp(8));
                play.setPadding(dp(18), dp(14), dp(14), dp(14));
                f.addView(play, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
                if (onPlay != null) {
                    play.setOnClickListener(v -> onPlay.run());
                    f.setOnClickListener(v -> onPlay.run());
                }
                yield f;
            }
            case CameraPreviewNode(State<Boolean> front, State<Boolean> flash,
                                  State<Integer> captureSignal, State<String> photoPath,
                                  boolean faceDetect) -> {
                yield cachedView(c, () -> {
                    FrameLayout frame = new FrameLayout(ctx);
                    frame.setBackgroundColor(android.graphics.Color.BLACK);
                    CameraPreviewView cam = new CameraPreviewView(ctx, front, flash, captureSignal, photoPath, faceDetect);
                    frame.addView(cam, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                    if (faceDetect) {
                        FaceOverlayView overlay = new FaceOverlayView(ctx, cam);
                        cam.setOverlay(overlay);
                        frame.addView(overlay, new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                    }
                    frame.setLayoutParams(new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                    return frame;
                });
            }
            case CompassNode(State<Double> heading, double sizeDp) -> {
                yield cachedView(c, () -> {
                    CompassView compass = new CompassView(ctx, heading);
                    int size = dp(sizeDp > 0 ? sizeDp : 120);
                    compass.setMinimumWidth(size);
                    compass.setMinimumHeight(size);
                    return compass;
                });
            }
            case WaveformNode(double heightDp, Color color) -> {
                yield cachedView(c, () -> {
                    WaveformView wv = new WaveformView(ctx, color != null ? color.toArgb() : Colors.INDIGO.toArgb());
                    wv.setLayoutParams(new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(heightDp > 0 ? heightDp : 48)));
                    return wv;
                });
            }
            case ParticlesNode(Color color, int count) -> {
                yield cachedView(c, () -> {
                    ParticlesView pv = new ParticlesView(ctx,
                        color != null ? color.toArgb() : Color.hex("#E53935").toArgb(), count);
                    pv.setLayoutParams(new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                    return pv;
                });
            }
            case BarChartNode(List<Double> values, Color color, double heightDp) -> {
                yield cachedView(c, () -> {
                    BarChartView bc = new BarChartView(ctx, values,
                        color != null ? color.toArgb() : Colors.INDIGO.toArgb());
                    bc.setLayoutParams(new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(heightDp > 0 ? heightDp : 140)));
                    return bc;
                });
            }
            case PieChartNode(List<Double> values, List<Color> colors, double sizeDp) -> {
                List<Integer> argb = new ArrayList<>();
                for (Color col : colors) argb.add(col.toArgb());
                if (argb.isEmpty()) argb.add(Colors.INDIGO.toArgb());
                yield cachedView(c, () -> {
                    PieChartView pc = new PieChartView(ctx, values, argb);
                    int size = dp(sizeDp > 0 ? sizeDp : 160);
                    pc.setMinimumWidth(size);
                    pc.setMinimumHeight(size);
                    pc.setLayoutParams(new LinearLayout.LayoutParams(size, size));
                    return pc;
                });
            }
            case RollingCounterNode(double target, int decimals) -> {
                TextView tv = new TextView(ctx);
                tv.setTextSize(20);
                tv.setTypeface(null, Typeface.BOLD);
                Integer tc = bodyTextColor();
                if (tc != null) tv.setTextColor(tc);
                tv.setText(formatCounter(0, decimals));
                android.animation.ValueAnimator anim = android.animation.ValueAnimator.ofFloat(0f, (float) target);
                anim.setDuration(900);
                anim.setInterpolator(new android.view.animation.DecelerateInterpolator());
                anim.addUpdateListener(a -> tv.setText(formatCounter((Float) a.getAnimatedValue(), decimals)));
                tv.post(anim::start);
                yield tv;
            }
            case MapNode(List<colibriui.core.nodes.media.MapPin> pins, State<Integer> selected) -> {
                yield cachedView(c, () -> {
                    PulseMapView mv = new PulseMapView(ctx, pins, selected);
                    mv.setLayoutParams(new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                    return mv;
                });
            }
            case BottomSheetNode(List<Component> children, State<Boolean> open) ->
                renderBottomSheet(children, open);
            case DialogNode(State<Boolean> open, String title, Component content,
                            List<Component> actions, boolean dismissible) ->
                renderDialog(open, title, content, actions, dismissible);
        };
    }

    // ---------- layout helpers ----------

    private LinearLayout vertical() {
        LinearLayout l = new LinearLayout(ctx);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setClipChildren(false); // las sombras (elevacion) no se amputan en diagonal
        l.setClipToPadding(false);
        return l;
    }

    private LinearLayout horizontal() {
        LinearLayout l = new LinearLayout(ctx);
        l.setOrientation(LinearLayout.HORIZONTAL);
        // Alineacion cruzada centrada por defecto (como Flutter/Compose):
        // iconos, texto y sliders de una fila quedan a la misma altura.
        l.setGravity(Gravity.CENTER_VERTICAL);
        l.setClipChildren(false);
        l.setClipToPadding(false);
        return l;
    }

    /** Anade un hijo a un LinearLayout respetando Expanded/Spacer segun la orientacion del padre. */
    private void addToLinear(LinearLayout parent, Component child, boolean verticalParent) {
        // Desenvolver StyledNode solo para detectar Expanded (el estilo se aplica a la vista interna).
        Component effective = child;
        Style style = null;
        if (child instanceof StyledNode sn) { effective = sn.child(); style = sn.style(); }

        if (effective instanceof ExpandedNode en) {
            View v = render(en.child());
            if (style != null) styleApplier.apply(v, style);
            // En Row el alto debe ser WRAP_CONTENT: con MATCH_PARENT, si todos los
            // hijos de la fila son Expanded, la fila colapsa (p. ej. teclas de 10dp
            // en la calculadora de ejemplo, medidas contra el Gap de 20px).
            v.setLayoutParams(verticalParent
                ? new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, en.flex())
                : new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, en.flex()));
            parent.addView(v);
            return;
        }
        if (effective instanceof SpacerNode) {
            View v = new View(ctx);
            v.setLayoutParams(verticalParent
                ? new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1)
                : new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1));
            parent.addView(v);
            return;
        }
        parent.addView(render(child));
    }

    private void addGridRow(LinearLayout grid, List<Component> rowChildren) {
        LinearLayout row = horizontal();
        for (Component child : rowChildren) {
            View v = render(child);
            v.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            row.addView(v);
        }
        grid.addView(row);
    }

    // ---------- tabs ----------

    private View renderTabs(List<Tab> tabs, State<Integer> selected, boolean bottomBar) {
        LinearLayout root = vertical();
        FrameLayout content = new FrameLayout(ctx);
        content.setLayoutParams(new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        List<Screen> screens = new ArrayList<>();
        for (Tab tab : tabs) {
            String key = tab.label() + "|" + tab.iconRes() + "|"
                + (tab.glyph() == null ? "" : tab.glyph().name());
            screens.add(tabScreens.computeIfAbsent(key, k -> tab.screen().get()));
        }
        for (int i = 0; i < screens.size(); i++) tabIndexByScreen.put(screens.get(i), i);

        LinearLayout bar = horizontal();
        List<LinearLayout> cells = new ArrayList<>();
        List<View> tabIcons = new ArrayList<>();
        List<TextView> tabLabels = new ArrayList<>();
        for (int i = 0; i < tabs.size(); i++) {
            final int index = i;
            LinearLayout cell = vertical();
            cell.setGravity(Gravity.CENTER_HORIZONTAL);
            cell.setPadding(dp(4), dp(6), dp(4), dp(6));
            cell.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            View icon = iconView(tabs.get(i).iconRes(), tabs.get(i).glyph(), dp(24), Colors.GRAY.toArgb());
            TextView label = new TextView(ctx);
            label.setText(tabs.get(i).label());
            label.setTextSize(12);
            label.setGravity(Gravity.CENTER);
            label.setPadding(0, dp(2), 0, 0);
            cell.addView(icon);
            cell.addView(label);
            cell.setOnClickListener(v -> selected.set(index));
            cells.add(cell);
            tabIcons.add(icon);
            tabLabels.add(label);
            bar.addView(cell);
        }

        Runnable showTab = () -> {
            // Eco de tecleo dentro de una pestaña: no reconstruir en mitad del
            // commit IME (mataria foco/teclado); diferir coalescido una vez.
            if (inEcho() && content.findFocus() instanceof android.widget.EditText) {
                if (!tabShowPending) {
                    tabShowPending = true;
                    content.post(() -> {
                        tabShowPending = false;
                        Runnable cur = activeTabsShow;
                        if (cur != null) cur.run();
                    });
                }
                return;
            }
            int idx = selected.get() == null ? 0 : Math.max(0, Math.min(tabs.size() - 1, selected.get()));
            // Ciclo de vida de visibilidad entre pestanas (solo al cambiar).
            if (idx != lastShownTab) {
                if (lastShownTabScreen != null) lastShownTabScreen.onHidden();
                lastShownTab = idx;
                lastShownTabScreen = screens.get(idx);
                lastShownTabScreen.onShown();
            }
            boolean dark = isDarkTheme();
            for (int i = 0; i < cells.size(); i++) {
                boolean isSelected = i == idx;
                int tint = isSelected
                    ? (dark ? lighten(Colors.INDIGO, 0.35).toArgb() : Colors.INDIGO.toArgb())
                    : Colors.GRAY.toArgb();
                View icon = tabIcons.get(i);
                if (icon instanceof GlyphView gv) gv.setGlyphColor(tint);
                else if (icon instanceof ImageView iv) iv.setColorFilter(tint);
                TextView label = tabLabels.get(i);
                label.setTextColor(tint);
                label.setTypeface(null, isSelected ? Typeface.BOLD : Typeface.NORMAL);
                cells.get(i).setBackground(isSelected
                    ? pillBackground(withAlpha(Colors.INDIGO, 31)) // INDIGO al 12%
                    : pillBackground(android.graphics.Color.TRANSPARENT));
            }
            FocusSnapshot tabSnap = captureFocus(content, imeVisible(content));
            content.removeAllViews();
            View v = render(screens.get(idx).build());
            v.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            content.addView(v);
            restoreFocusPosted(content, tabSnap);
        };
        // onMount UNA sola vez por instancia de pestana; su callback delega
        // en el showTab vigente y solo repinta si esa pestana es la visible:
        // los estados de fondo (p. ej. el ticker de Live cada 2,5s) no deben
        // reconstruir la pestana activa (destruia superficies = parpadeo).
        activeTabsShow = showTab;
        activeTabSelected = selected;
        activeTabsCount = tabs.size();
        for (Screen screen : screens) {
            if (tabMounted.add(screen)) {
                final Screen ref = screen;
                screen.onMount(() -> {
                    Integer mine = tabIndexByScreen.get(ref);
                    if (mine != null && clampedTab(activeTabSelected, activeTabsCount) == mine) {
                        runTabsShow();
                    }
                });
            }
        }
        // Un solo observer por State de pestana (antes se sumaba uno por render).
        if (observedTabStates.add(selected)) selected.observe(tabSelectedDelegate);
        showTab.run();

        if (bottomBar) {
            bar.setBackgroundColor(isDarkTheme() ? Color.hex("#1E1E1E").toArgb() : android.graphics.Color.WHITE);
            bar.setElevation(dp(8));
            bar.setPadding(dp(8), dp(6), dp(8), dp(8)); // el inset de gestos lo aplica AndroidHost
            root.addView(content);
            root.addView(bar);
        } else {
            root.addView(bar);
            root.addView(content);
        }
        return root;
    }

    // ---------- bottom sheet / contadores ----------

    private View renderBottomSheet(List<Component> children, State<Boolean> open) {
        FrameLayout root = new FrameLayout(ctx);
        root.setLayoutParams(new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        View scrim = new View(ctx);
        scrim.setBackgroundColor(0x73000000);
        scrim.setOnClickListener(v -> open.set(false));
        root.addView(scrim, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        LinearLayout panel = vertical();
        android.graphics.drawable.GradientDrawable panelBg = new android.graphics.drawable.GradientDrawable();
        panelBg.setShape(android.graphics.drawable.GradientDrawable.RECTANGLE);
        panelBg.setCornerRadius(dp(24));
        panelBg.setColor(isDarkTheme() ? Color.hex("#1E1E1E").toArgb() : android.graphics.Color.WHITE);
        panel.setBackground(panelBg);
        panel.setElevation(dp(8));
        panel.setPadding(dp(16), dp(16), dp(16), dp(16));
        for (Component child : children) panel.addView(render(child));
        root.addView(panel, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));
        Runnable paint = () -> {
            boolean isOpen = Boolean.TRUE.equals(open.get());
            root.setVisibility(isOpen ? View.VISIBLE : View.GONE);
            if (isOpen) {
                panel.setTranslationY(dp(280));
                panel.animate().translationY(0f).setDuration(300)
                    .setInterpolator(new android.view.animation.DecelerateInterpolator()).start();
            }
        };
        observeOnce(open, paint);
        root.setVisibility(Boolean.TRUE.equals(open.get()) ? View.VISIBLE : View.GONE);
        return root;
    }

    /** Dialogo centrado (espejo de renderBottomSheet, panel centrado con titulo/acciones). */
    private View renderDialog(State<Boolean> open, String title, Component content,
                              List<Component> actions, boolean dismissible) {
        FrameLayout root = new FrameLayout(ctx);
        root.setLayoutParams(new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        View scrim = new View(ctx);
        scrim.setBackgroundColor(0x73000000);
        // El scrim absorbe SIEMPRE los toques (modal): dismissible solo
        // decide si tocar fuera cierra; nunca deja pasar el toque detras.
        scrim.setClickable(true);
        if (dismissible) scrim.setOnClickListener(v -> open.set(false));
        root.addView(scrim, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        LinearLayout panel = vertical();
        android.graphics.drawable.GradientDrawable panelBg = new android.graphics.drawable.GradientDrawable();
        panelBg.setShape(android.graphics.drawable.GradientDrawable.RECTANGLE);
        panelBg.setCornerRadius(dp(24));
        panelBg.setColor(isDarkTheme() ? Color.hex("#1E1E1E").toArgb() : android.graphics.Color.WHITE);
        panel.setBackground(panelBg);
        panel.setElevation(dp(8));
        panel.setPadding(dp(20), dp(16), dp(20), dp(16));
        panel.setClickable(true); // el panel absorbe toques (no cierran por el fondo)
        if (title != null && !title.isBlank()) {
            TextView t = textView(title, null, 18, true);
            panel.addView(t);
            panel.addView(new View(ctx), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(12)));
        }
        // Contenido scrolleable con alto acotado: titulo y acciones quedan
        // siempre visibles aunque el contenido sea largo.
        View contentView = render(content);
        int screenW = ctx.getResources().getDisplayMetrics().widthPixels;
        int screenH = ctx.getResources().getDisplayMetrics().heightPixels;
        int capH = (int) (screenH * 0.55f);
        contentView.measure(
            View.MeasureSpec.makeMeasureSpec(Math.max(0, screenW - dp(88)), View.MeasureSpec.AT_MOST),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        ScrollView contentScroll = new ScrollView(ctx);
        contentScroll.addView(contentView);
        contentScroll.setLayoutParams(new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            Math.min(contentView.getMeasuredHeight(), capH)));
        panel.addView(contentScroll);
        if (!actions.isEmpty()) {
            FrameLayout actionsBox = new FrameLayout(ctx);
            FlowLayout flow = new FlowLayout(ctx);
            boolean first = true;
            for (Component action : actions) {
                View av = render(action);
                FlowLayout.MarginLayoutParams alp = new FlowLayout.MarginLayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                if (!first) alp.leftMargin = dp(8);
                first = false;
                flow.addView(av, alp);
            }
            actionsBox.addView(flow, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.END));
            LinearLayout.LayoutParams boxLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            boxLp.topMargin = dp(16);
            panel.addView(actionsBox, boxLp);
        }
        FrameLayout.LayoutParams panelLp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        panelLp.setMargins(dp(24), dp(16), dp(24), dp(16));
        root.addView(panel, panelLp);
        Runnable paint = () -> {
            boolean isOpen = Boolean.TRUE.equals(open.get());
            root.setVisibility(isOpen ? View.VISIBLE : View.GONE);
            if (isOpen) {
                panel.setAlpha(0f);
                panel.setScaleX(0.9f);
                panel.setScaleY(0.9f);
                panel.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(180)
                    .setInterpolator(new android.view.animation.DecelerateInterpolator()).start();
            }
        };
        observeOnce(open, paint);
        root.setVisibility(Boolean.TRUE.equals(open.get()) ? View.VISIBLE : View.GONE);
        return root;
    }

    private static String formatCounter(double value, int decimals) {
        if (decimals <= 0) {
            return String.format(java.util.Locale.US, "%,.0f", value);
        }
        return String.format(java.util.Locale.US, "%." + decimals + "f", value);
    }

    // ---------- premium helpers ----------

    /** ¿Tema oscuro activo? Se infiere de la luminancia del fondo de pantalla del tema. */
    private boolean isDarkTheme() {
        Color bg = colibriui.theme.Themes.current().screen().background();
        if (bg == null) return false;
        double lum = (0.299 * bg.r() + 0.587 * bg.g() + 0.114 * bg.b()) / 255.0;
        return lum < 0.5;
    }

    /** Color de texto del token body si el tema lo define (null = no tocar). */
    private Integer bodyTextColor() {
        Color c = colibriui.theme.Themes.current().body().color();
        return c != null ? c.toArgb() : null;
    }

    private static Color lighten(Color c, double fraction) {
        return Color.rgb(
            (int) Math.round(c.r() + (255 - c.r()) * fraction),
            (int) Math.round(c.g() + (255 - c.g()) * fraction),
            (int) Math.round(c.b() + (255 - c.b()) * fraction));
    }

    private static int withAlpha(Color c, int alpha255) {
        return (alpha255 << 24) | ((c.toArgb()) & 0x00FFFFFF);
    }

    /**
     * Vista de icono unificada: glyph predefinido del framework (vectorial)
     * o recurso drawable (tintArgb=0 = sin teñir, color propio del recurso).
     */
    private View iconView(int res, Glyph glyph, int sizePx, int tintArgb) {
        if (glyph != null) {
            GlyphView gv = new GlyphView(ctx, glyph, tintArgb != 0 ? tintArgb : glyphDefaultColor());
            gv.setMinimumWidth(sizePx);
            gv.setMinimumHeight(sizePx);
            gv.setLayoutParams(new LinearLayout.LayoutParams(sizePx, sizePx));
            return gv;
        }
        ImageView iv = new ImageView(ctx);
        iv.setImageResource(res);
        if (tintArgb != 0) iv.setColorFilter(tintArgb);
        iv.setLayoutParams(new LinearLayout.LayoutParams(sizePx, sizePx));
        return iv;
    }

    private int glyphDefaultColor() {
        Integer c = bodyTextColor();
        return c != null ? c : Color.hex("#212121").toArgb();
    }

    private android.graphics.drawable.GradientDrawable pillBackground(int argb) {
        android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable();
        g.setShape(android.graphics.drawable.GradientDrawable.RECTANGLE);
        g.setCornerRadius(dp(999));
        g.setColor(argb);
        return g;
    }

    private android.graphics.drawable.GradientDrawable ovalBackground(int argb) {
        android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable();
        g.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        g.setColor(argb);
        return g;
    }

    private android.graphics.drawable.GradientDrawable gradientBackground(Gradient gradient, double radiusDp) {
        android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.TL_BR,
            new int[]{gradient.start().toArgb(), gradient.end().toArgb()});
        g.setCornerRadius(dp(radiusDp));
        return g;
    }

    private android.graphics.drawable.GradientDrawable fieldBackground(int strokeColor, int fillColor, int strokeDp) {
        android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable();
        g.setShape(android.graphics.drawable.GradientDrawable.RECTANGLE);
        g.setCornerRadius(dp(8));
        g.setColor(fillColor);
        g.setStroke(dp(strokeDp), strokeColor);
        return g;
    }

    private int fieldFill() { return isDarkTheme() ? 0xFF1E1E2E : 0xFFF9F9F9; }
    private int fieldStroke() { return isDarkTheme() ? 0xFF3A3A4E : 0xFFE0E0E0; }

    /** Aspecto pulido de campo: fondo suave, radio SM, borde que se tiñe al enfocar. */
    private void polishField(EditText e) {
        e.setBackground(fieldBackground(fieldStroke(), fieldFill(), 1));
        if (isDarkTheme()) {
            Integer body = bodyTextColor();
            e.setTextColor(body != null ? body : 0xFFE8E8F0);
            e.setHintTextColor(0xFF8A8A9E);
        }
        int pad = dp(12);
        e.setPadding(pad, pad, pad, pad);
        e.setOnFocusChangeListener((v, hasFocus) ->
            e.setBackground(fieldBackground(hasFocus ? Colors.INDIGO.toArgb() : fieldStroke(), fieldFill(), hasFocus ? 2 : 1)));
    }

    private void loadImage(ImageView iv, String url) {
        // Compatibilidad: el encaje se infiere del scaleType ya puesto en la vista.
        ImageFit fit = iv.getScaleType() == ImageView.ScaleType.CENTER_CROP
            ? ImageFit.COVER : ImageFit.CONTAIN;
        loadImage(iv, url, fit);
    }

    private void loadImage(ImageView iv, String url, ImageFit fit) {
        if (url == null || url.isBlank()) return;
        ImageFit effective = fit == null ? ImageFit.COVER : fit;
        ImageView.ScaleType st = switch (effective) {
            case COVER -> ImageView.ScaleType.CENTER_CROP;
            // FIT_CENTER (no CENTER_INSIDE): contain de verdad, escalando
            // hacia arriba si la imagen es menor que el marco.
            case CONTAIN -> ImageView.ScaleType.FIT_CENTER;
            case FILL -> ImageView.ScaleType.FIT_XY;
        };
        if (url.startsWith("http://") || url.startsWith("https://")) {
            // Sin cache: placeholder centrado con aire; en cuanto llega, ImageLoader lo pone.
            iv.setImageResource(android.R.drawable.ic_menu_gallery);
            iv.setBackgroundColor(Colors.GRAY_LIGHT.toArgb());
            iv.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            int pad = dp(40);
            iv.setPadding(pad, pad, pad, pad);
            ImageLoader.loadInto(ctx, iv, url, st);
            return;
        }
        if (tryLoadAsset(iv, url)) {
            iv.setScaleType(st);
        } else {
            iv.setImageResource(android.R.drawable.ic_menu_gallery);
            iv.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            int pad = dp(40);
            iv.setPadding(pad, pad, pad, pad);
        }
    }

    // --- observe unico por State (Dialog/BottomSheet): un delegado por State
    // que invoca al paint vigente; sin esto cada render sumaba un listener. ---
    private final java.util.Map<State<?>, Runnable> statePaintCurrent = new java.util.IdentityHashMap<>();
    private final java.util.Set<State<?>> statePaintRegistered =
        java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());

    private void observeOnce(State<?> state, Runnable paint) {
        statePaintCurrent.put(state, paint);
        if (statePaintRegistered.add(state)) {
            state.observe(() -> {
                Runnable cur = statePaintCurrent.get(state);
                if (cur != null) cur.run();
            });
        }
    }

    /** Aplica el estado deshabilitado/habilitado de forma simetrica (vistas cacheadas incluidas). */
    private static void applyDisabled(View v, boolean disabled) {
        setEnabledRecursive(v, !disabled);
        v.setAlpha(disabled ? 0.45f : 1f);
    }

    private static void applyRipple(View v, Color color) {
        if (android.os.Build.VERSION.SDK_INT >= 23) {
            int argb = color != null ? color.toArgb() : (Colors.INDIGO.toArgb() & 0x33FFFFFF);
            android.content.res.ColorStateList rippleColor =
                android.content.res.ColorStateList.valueOf(argb);
            v.setForeground(new android.graphics.drawable.RippleDrawable(rippleColor, null, null));
            v.setClickable(true);
        }
    }

    /** Tiñe de blanco los iconos de un slot de Header (glyphs e ImageButton). */
    private static void tintHeaderIcons(View v) {
        if (v instanceof GlyphView gv) {
            gv.setGlyphColor(android.graphics.Color.WHITE);
        } else if (v instanceof android.widget.ImageButton ib) {
            ib.setColorFilter(android.graphics.Color.WHITE);
        }
        if (v instanceof ViewGroup g) {
            for (int i = 0; i < g.getChildCount(); i++) tintHeaderIcons(g.getChildAt(i));
        }
    }

    /** Reaplica el efecto de un wrapper decorador sobre una vista ya renderizada. */
    private void applyWrapper(Component wrapper, View v) {
        if (wrapper instanceof StyledNode sn) {
            styleApplier.apply(v, sn.style());
        } else if (wrapper instanceof ClickableNode cn) {
            if (cn.action() != null) v.setOnClickListener(x -> cn.action().run());
        } else if (wrapper instanceof LongPressNode lp) {
            if (lp.action() != null) v.setOnLongClickListener(x -> { lp.action().run(); return true; });
        } else if (wrapper instanceof DisabledNode dn) {
            applyDisabled(v, dn.isDisabled());
        } else if (wrapper instanceof AnimNode an) {
            applyAnim(v, an.kind(), an.durationMs());
        } else if (wrapper instanceof ContentDescriptionNode cd) {
            v.setContentDescription(cd.label());
        } else if (wrapper instanceof RippleNode rn) {
            applyRipple(v, rn.color());
        }
    }

    /** Deshabilita recursivamente un subarbol (DisabledNode). */
    private static void setEnabledRecursive(View v, boolean enabled) {
        v.setEnabled(enabled);
        if (v instanceof ViewGroup g) {
            for (int i = 0; i < g.getChildCount(); i++) setEnabledRecursive(g.getChildAt(i), enabled);
        }
    }

    private void applyAnim(View v, AnimKind kind, long durationMs) {
        long d = durationMs > 0 ? durationMs : 300;
        v.post(() -> {
            switch (kind) {
                case FADE -> {
                    v.setAlpha(0f);
                    v.animate().alpha(1f).setDuration(d).start();
                }
                case SLIDE_UP -> {
                    v.setTranslationY(dp(24));
                    v.setAlpha(0f);
                    v.animate().translationY(0f).alpha(1f).setDuration(d).start();
                }
                case SCALE_IN -> {
                    v.setScaleX(0.8f); v.setScaleY(0.8f); v.setAlpha(0f);
                    v.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(d).start();
                }
                case PRESS -> v.setOnTouchListener((view, event) -> {
                    if (event.getAction() == android.view.MotionEvent.ACTION_DOWN) {
                        view.animate().scaleX(0.97f).scaleY(0.97f).setDuration(150).start();
                    } else if (event.getAction() == android.view.MotionEvent.ACTION_UP
                            || event.getAction() == android.view.MotionEvent.ACTION_CANCEL) {
                        view.animate().scaleX(1f).scaleY(1f).setDuration(150).start();
                    }
                    return false; // no consumir: el click sigue funcionando
                });
                case SHIMMER -> {
                    android.animation.ValueAnimator pulse = android.animation.ValueAnimator.ofFloat(0.55f, 1f);
                    pulse.setDuration(d);
                    pulse.setRepeatCount(android.animation.ValueAnimator.INFINITE);
                    pulse.setRepeatMode(android.animation.ValueAnimator.REVERSE);
                    pulse.addUpdateListener(a -> v.setAlpha((Float) a.getAnimatedValue()));
                    pulse.start();
                }
            }
        });
    }

    private View renderSegmented(List<String> options, State<Integer> selected) {
        boolean dark = isDarkTheme();
        LinearLayout track = horizontal();
        track.setBackground(pillBackground(Color.hex(dark ? "#2C2C2C" : "#F5F5F5").toArgb()));
        int pad = dp(4);
        track.setPadding(pad, pad, pad, pad);
        List<TextView> buttons = new ArrayList<>();
        for (int i = 0; i < options.size(); i++) {
            final int index = i;
            TextView tv = new TextView(ctx);
            tv.setText(options.get(i));
            tv.setTextSize(13);
            tv.setSingleLine(true);
            tv.setGravity(Gravity.CENTER);
            tv.setPadding(dp(8), dp(8), dp(8), dp(8));
            tv.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            tv.setOnClickListener(v -> selected.set(index));
            buttons.add(tv);
            track.addView(tv);
        }
        Runnable paint = () -> {
            for (int i = 0; i < buttons.size(); i++) {
                boolean isSelected = selected.get() != null && selected.get() == i;
                TextView tv = buttons.get(i);
                tv.setTypeface(null, isSelected ? Typeface.BOLD : Typeface.NORMAL);
                tv.setTextColor(isSelected
                    ? Color.hex(dark ? "#FFFFFF" : "#212121").toArgb()
                    : Colors.GRAY.toArgb());
                if (isSelected) {
                    android.graphics.drawable.GradientDrawable pill = pillBackground(
                        Color.hex(dark ? "#424242" : "#FFFFFF").toArgb());
                    tv.setBackground(pill);
                    tv.setElevation(dp(1));
                } else {
                    tv.setBackground(null);
                    tv.setElevation(0);
                }
            }
        };
        selected.observe(paint);
        paint.run();
        return track;
    }

    private View renderAccordion(String title, Component content, State<Boolean> expanded) {
        LinearLayout column = vertical();
        LinearLayout header = horizontal();
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView titleView = new TextView(ctx);
        titleView.setText(title);
        titleView.setTextSize(16);
        titleView.setTypeface(null, Typeface.BOLD);
        Integer titleColor = bodyTextColor();
        if (titleColor != null) titleView.setTextColor(titleColor);
        titleView.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView chevron = new TextView(ctx);
        chevron.setText("⌄");
        chevron.setTextSize(22);
        chevron.setTextColor(Colors.GRAY.toArgb());
        chevron.setGravity(Gravity.CENTER);
        header.addView(titleView);
        header.addView(chevron);
        View body = render(content);
        body.setPadding(0, dp(12), 0, dp(12)); // mismos bordes que el titulo: sin doble indentacion
        header.setOnClickListener(v -> expanded.set(!Boolean.TRUE.equals(expanded.get())));
        Runnable paint = () -> {
            boolean open = Boolean.TRUE.equals(expanded.get());
            body.setVisibility(open ? View.VISIBLE : View.GONE);
            chevron.animate().rotation(open ? 180f : 0f).setDuration(200).start();
        };
        expanded.observe(paint);
        column.addView(header);
        column.addView(body);
        View divider = new View(ctx);
        divider.setBackgroundColor(Color.hex("#EEEEEE").toArgb());
        divider.setLayoutParams(new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));
        column.addView(divider);
        // Pintar sin animar el primer estado (evita giro inicial raro).
        body.setVisibility(Boolean.TRUE.equals(expanded.get()) ? View.VISIBLE : View.GONE);
        chevron.setRotation(Boolean.TRUE.equals(expanded.get()) ? 180f : 0f);
        return column;
    }

    private View renderRatingInput(State<Integer> state, int max) {
        LinearLayout row = horizontal();
        List<TextView> stars = new ArrayList<>();
        for (int i = 1; i <= max; i++) {
            final int value = i;
            TextView star = new TextView(ctx);
            star.setText("★");
            star.setTextSize(26);
            star.setPadding(dp(4), dp(4), dp(4), dp(4));
            star.setOnClickListener(v -> state.set(value));
            stars.add(star);
            row.addView(star);
        }
        Runnable paint = () -> {
            int current = state.get() == null ? 0 : state.get();
            // Sin valorar en tema oscuro: gris medio (el #E0E0E0 claro parecia
            // "todo lleno" sobre fondo oscuro).
            int empty = Color.hex(isDarkTheme() ? "#5A5A6E" : "#E0E0E0").toArgb();
            for (int i = 0; i < stars.size(); i++) {
                stars.get(i).setTextColor(i < current
                    ? Color.hex("#FFB800").toArgb() : empty);
            }
        };
        state.observe(paint);
        paint.run();
        return row;
    }

    private View renderFieldOTP(int length, State<String> state) {
        LinearLayout row = horizontal();
        row.setGravity(Gravity.CENTER_VERTICAL);
        List<EditText> boxes = new ArrayList<>();
        boolean[] otpSyncing = {false};
        String initial = state.get() == null ? "" : state.get();
        for (int i = 0; i < length; i++) {
            EditText box = new EditText(ctx);
            box.setInputType(InputType.TYPE_CLASS_NUMBER);
            box.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(1)});
            box.setGravity(Gravity.CENTER);
            box.setTextSize(20);
            box.setBackground(fieldBackground(fieldStroke(), fieldFill(), 1));
            if (isDarkTheme()) {
                Integer body = bodyTextColor();
                box.setTextColor(body != null ? body : 0xFFE8E8F0);
            }
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(48), dp(56), 1);
            lp.setMargins(dp(4), 0, dp(4), 0);
            box.setLayoutParams(lp);
            if (i < initial.length()) box.setText(String.valueOf(initial.charAt(i)));
            final int index = i;
            box.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
                @Override public void afterTextChanged(Editable s) {
                    if (otpSyncing[0]) return;
                    String joined = joinOtp(boxes);
                    if (!Objects.equals(state.get(), joined)) {
                        beginEcho();
                        try { state.set(joined); } finally { endEcho(); }
                    }
                    if (!s.toString().isEmpty() && index + 1 < boxes.size()) {
                        boxes.get(index + 1).requestFocus();
                    }
                }
            });
            box.setOnKeyListener((v, keyCode, event) -> {
                if (keyCode == android.view.KeyEvent.KEYCODE_DEL
                        && event.getAction() == android.view.KeyEvent.ACTION_DOWN
                        && box.getText().toString().isEmpty() && index > 0) {
                    boxes.get(index - 1).requestFocus();
                    return true;
                }
                return false;
            });
            boxes.add(box);
            row.addView(box);
        }
        state.observe(() -> {
            String value = state.get() == null ? "" : state.get();
            if (!value.equals(joinOtp(boxes))) {
                otpSyncing[0] = true;
                try {
                    for (int i = 0; i < boxes.size(); i++) {
                        String digit = i < value.length() ? String.valueOf(value.charAt(i)) : "";
                        if (!boxes.get(i).getText().toString().equals(digit)) boxes.get(i).setText(digit);
                    }
                } finally {
                    otpSyncing[0] = false;
                }
            }
        });
        return row;
    }

    private static String joinOtp(List<EditText> boxes) {
        StringBuilder sb = new StringBuilder();
        for (EditText box : boxes) sb.append(box.getText());
        return sb.toString();
    }

    // ---------- input helpers ----------

    /** Binding bidireccional EditText &lt;-&gt; State&lt;String&gt; con guardia anti-bucle. */
    private void bindText(EditText e, State<String> state) {
        if (state == null) return;
        if (state.get() != null) e.setText(state.get());
        boolean[] updating = {false};
        e.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable s) {
                if (!updating[0] && !Objects.equals(state.get(), s.toString())) {
                    beginEcho();
                    try { state.set(s.toString()); } finally { endEcho(); }
                }
            }
        });
        state.observe(() -> {
            String v = state.get() == null ? "" : state.get();
            if (!Objects.equals(e.getText().toString(), v)) {
                int selStart = e.getSelectionStart();
                int selEnd = e.getSelectionEnd();
                updating[0] = true;
                e.setText(v);
                int len = e.getText().length();
                e.setSelection(Math.max(0, Math.min(selStart, len)),
                               Math.max(Math.max(0, Math.min(selStart, len)), Math.min(selEnd, len)));
                updating[0] = false;
            }
        });
    }

    private View renderSlider(double min, double max, double step, State<Double> state) {
        SeekBar sb = new SeekBar(ctx);
        // Tinte propio: progreso/thumb turquesa y pista visible en tema oscuro
        // (el drawable por defecto se perdia sobre fondos oscuros).
        if (android.os.Build.VERSION.SDK_INT >= 21) {
            sb.setThumbTintList(android.content.res.ColorStateList.valueOf(0xFF009688));
        }
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            sb.setProgressTintList(android.content.res.ColorStateList.valueOf(0xFF009688));
            int track = isDarkTheme() ? 0xFF55556E : 0xFFBDBDBD;
            sb.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(track));
        }
        double effectiveStep0 = step > 0 ? step : (max - min) / 1000.0;
        if (effectiveStep0 <= 0) effectiveStep0 = 1;
        final double effectiveStep = effectiveStep0;
        int steps = (int) Math.round((max - min) / effectiveStep);
        sb.setMax(Math.max(1, steps));
        boolean[] updating = {false};
        Runnable apply = () -> {
            double val = state.get() == null ? min : state.get();
            int pos = (int) Math.round((val - min) / effectiveStep);
            pos = Math.max(0, Math.min(sb.getMax(), pos));
            if (sb.getProgress() != pos) {
                updating[0] = true;
                sb.setProgress(pos);
                updating[0] = false;
            }
        };
        apply.run();
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && !updating[0]) state.set(min + progress * effectiveStep);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) { }
            @Override public void onStopTrackingTouch(SeekBar seekBar) { }
        });
        state.observe(apply);
        return sb;
    }

    private Calendar parseIsoDate(String iso) {
        Calendar cal = Calendar.getInstance();
        if (iso != null && iso.matches("\\d{4}-\\d{2}-\\d{2}")) {
            cal.set(Integer.parseInt(iso.substring(0, 4)),
                    Integer.parseInt(iso.substring(5, 7)) - 1,
                    Integer.parseInt(iso.substring(8, 10)));
        }
        return cal;
    }

    private int[] parseHm(String hm) {
        if (hm != null && hm.matches("\\d{2}:\\d{2}")) {
            return new int[]{Integer.parseInt(hm.substring(0, 2)), Integer.parseInt(hm.substring(3, 5))};
        }
        Calendar cal = Calendar.getInstance();
        return new int[]{cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE)};
    }

    private boolean tryLoadAsset(ImageView iv, String assetPath) {
        try (InputStream in = ctx.getAssets().open(assetPath)) {
            android.graphics.Bitmap bmp = BitmapFactory.decodeStream(in);
            if (bmp != null) { iv.setImageBitmap(bmp); return true; }
        } catch (Exception ignored) { }
        return false;
    }

    // ---------- basicos ----------

    private TextView textView(String text, Color color, int sizeDip, boolean bold) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP, sizeDip);
        if (bold) tv.setTypeface(null, Typeface.BOLD);
        // Sin color explicito: el color de texto del tema (body) si lo define
        // (temas oscuros), o casi-negro propio (el gris del sistema se ve lavado).
        if (color != null) {
            tv.setTextColor(color.toArgb());
        } else {
            Integer bodyColor = bodyTextColor();
            tv.setTextColor(bodyColor != null ? bodyColor : Color.hex("#212121").toArgb());
        }
        return tv;
    }

    private Button filledButton(String label, int bgColor, Runnable action) {
        Button b = new Button(ctx);
        b.setAllCaps(false);
        b.setText(label);
        android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
        bg.setShape(android.graphics.drawable.GradientDrawable.RECTANGLE);
        bg.setCornerRadius(dp(12)); // radios consistentes con el resto del sistema (MD)
        bg.setColor(bgColor);
        b.setBackground(bg);
        b.setElevation(dp(2));
        b.setTextColor(android.graphics.Color.WHITE);
        if (action != null) b.setOnClickListener(v -> action.run());
        return b;
    }

    private int dp(double v) { return styleApplier.dp(v); }
}
