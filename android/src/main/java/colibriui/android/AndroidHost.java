package colibriui.android;

import android.app.Activity;
import android.os.Bundle;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import java.util.ArrayDeque;
import java.util.Deque;

import colibriui.core.Component;
import colibriui.core.Screen;
import colibriui.core.nodes.layout.ColumnNode;

import java.util.List;

/**
 * El "motor" de recomposicion: una unica Activity con un solo contenedor
 * que se vacia y reconstruye cuando cambia cualquier {@code State}
 * observado por la pantalla actual.
 *
 * <p>Dos formas de uso:
 * <ul>
 *   <li><b>Con Screens (recomendado)</b>: {@link #rootScreen()} devuelve la
 *       pantalla raiz; el host mantiene una pila navegable (ver Navigator).</li>
 *   <li><b>Directa</b>: sobreescribir {@link #build()} y observar los estados
 *       en {@code onCreate} ANTES de llamar a {@code super.onCreate(b)}.</li>
 * </ul>
 *
 * <p>MVP: reconstruye todo el arbol en cada cambio, siempre en el hilo UI
 * (los cambios de estado desde otros hilos se publican con post()).
 * Optimizacion futura: reconciliacion por SlotTable (ver docs/diseno.md).
 */
public abstract class AndroidHost extends Activity {

    private FrameLayout root;
    private AndroidRenderer renderer;
    private final Deque<Screen> stack = new ArrayDeque<>();

    /** Pantalla raiz de la pila. Por defecto null (si sobreescribes build(), no se usa). */
    protected Screen rootScreen() { return null; }

    /** Arbol actual. Por defecto: la pantalla en la cima de la pila. */
    protected Component build() {
        Screen current = stack.peek();
        return current != null ? current.build() : new ColumnNode(List.of());
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Modo oscuro automatico: si el sistema esta en noche y la app no
        // registro un tema propio (Themes.set antes de super.onCreate),
        // se aplica Theme.dark(). Si la app registro el suyo, manda el suyo.
        int night = getResources().getConfiguration().uiMode
            & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
        if (night == android.content.res.Configuration.UI_MODE_NIGHT_YES) {
            colibriui.theme.Themes.setAuto(colibriui.theme.Theme.dark());
        }
        super.onCreate(savedInstanceState);
        renderer = new AndroidRenderer(this);
        root = new FrameLayout(this);
        // Edge-to-edge (target 36): levantar el contenido sobre la barra de
        // gestos/navegacion Y sobre el teclado (IME) para que nada quede
        // tapado abajo (adjustResize ya no basta con decor fitsSystemWindows=false).
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            // Safe area completa: arriba la status bar (pantallas sin Header
            // ya no quedan pisadas por el reloj) y abajo gestos/teclado.
            v.setPadding(0, topInset(insets), 0, bottomInset(insets));
            // Seguimiento del teclado: al cerrarse, vaciar el rebuild que se
            // difirio por eco de tecleo (ver rebuild()).
            boolean nowImeOpen = imeBottom(insets) > 0;
            if (imeOpen && !nowImeOpen && rebuildPending) {
                rebuildPending = false;
                v.post(() -> rebuild());
            }
            imeOpen = nowImeOpen;
            return insets;
        });
        setContentView(root);
        Navigator.bind(this);
        Screen initial = rootScreen();
        if (initial != null) {
            stack.push(initial);
            initial.onMount(rebuildFor(initial));
            initial.onShown();
        }
        rebuild();
    }

    private boolean rebuildPending;
    private boolean imeOpen;

    /** Vuelve a construir el arbol y lo reemplaza entero (en el hilo UI). */
    public final void rebuild() {
        // Eco de tecleo capturado AHORA: si el rebuild nace dentro del commit
        // del IME (afterTextChanged -> state.set), reconstruir desacoplaria el
        // campo y Android cerraria el teclado en cada tecla. Se difiere: el
        // State ya quedo actualizado; al cerrarse el teclado se vacia.
        boolean echo = renderer.inEcho();
        Runnable doRebuild = () -> {
            if (echo && root.findFocus() instanceof android.widget.EditText) {
                rebuildPending = true;
                return;
            }
            rebuildPending = false;
            // Fondo del tema en el contenedor raiz: pantallas sin Screen() no quedan blancas.
            var bg = colibriui.theme.Themes.current().screen().background();
            if (bg != null) root.setBackgroundColor(bg.toArgb());
            // Capturar foco/seleccion ANTES de desmontar; desmontar primero
            // hace que cachedView no repita el detach en mitad del render.
            AndroidRenderer.FocusSnapshot snap = AndroidRenderer.captureFocus(root, imeOpen);
            root.removeAllViews();
            View view = renderer.render(build());
            root.addView(view, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
            // Restauracion POSTEADA (tras el traversal): foco + seleccion +
            // teclado forzado solo si estaba abierto antes del rebuild.
            AndroidRenderer.restoreFocusPosted(root, snap);
        };
        if (Looper.myLooper() == Looper.getMainLooper()) {
            doRebuild.run();
        } else if (root != null) {
            root.post(doRebuild);
        }
    }

    // ---------- pila de navegacion (usado por Navigator) ----------

    /**
     * Callback de rebuild propio de cada pantalla: solo repinta si sigue
     * siendo la cima de la pila. Sin esto, un timer de una pantalla bajo
     * otra (p. ej. el ticker de Live bajo Preview) reconstruia la pantalla
     * visible cada tick (superficies destruidas = parpadeo).
     */
    private Runnable rebuildFor(Screen screen) {
        return () -> {
            if (stack.peek() == screen) rebuild();
        };
    }

    final void pushScreen(Screen screen) {
        Screen prev = stack.peek();
        if (prev != null) prev.onHidden();
        stack.push(screen);
        screen.onMount(rebuildFor(screen));
        screen.onShown();
        rebuild();
    }

    final boolean popScreen() {
        if (stack.size() <= 1) return false;
        Screen popped = stack.pop();
        popped.onHidden();
        popped.onUnmount();
        Screen revealed = stack.peek();
        if (revealed != null) revealed.onShown();
        rebuild();
        return true;
    }

    final void replaceScreen(Screen screen) {
        if (!stack.isEmpty()) {
            Screen old = stack.pop();
            old.onHidden();
            old.onUnmount();
        }
        pushScreen(screen);
    }

    final void popToRootScreen() {
        while (stack.size() > 1) {
            Screen popped = stack.pop();
            popped.onHidden();
            popped.onUnmount();
        }
        Screen rootTop = stack.peek();
        if (rootTop != null) rootTop.onShown();
        rebuild();
    }

    @Override
    protected void onPause() {
        super.onPause();
        // App a segundo plano: pausar videos visibles (siguen si la app vuelve).
        setVideosPaused(root, true);
    }

    @Override
    protected void onResume() {
        super.onResume();
        setVideosPaused(root, false);
    }

    /** Pausa/reanuda todos los VideoPlayerView del subarbol. */
    private static void setVideosPaused(View v, boolean paused) {
        if (v == null) return;
        if (v instanceof VideoPlayerView pv) {
            if (paused) pv.pauseForLifecycle(); else pv.resumeForLifecycle();
        }
        if (v instanceof ViewGroup g) {
            for (int i = 0; i < g.getChildCount(); i++) setVideosPaused(g.getChildAt(i), paused);
        }
    }

    final Screen currentScreen() { return stack.peek(); }

    private static int bottomInset(android.view.WindowInsets insets) {
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            return Insets30.bottomInset(insets);
        }
        return insets.getSystemWindowInsetBottom();
    }

    private static int imeBottom(android.view.WindowInsets insets) {
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            return Insets30.imeBottom(insets);
        }
        return 0; // pre-30 sin tracking: la supresion de eco sigue funcionando
    }

    private static int topInset(android.view.WindowInsets insets) {
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            return Insets30.topInset(insets);
        }
        return insets.getSystemWindowInsetTop();
    }

    /** Clase aislada: solo se carga en API 30+ (WindowInsets.Type no existe antes). */
    private static final class Insets30 {
        static int bottomInset(android.view.WindowInsets insets) {
            int nav = insets.getInsets(android.view.WindowInsets.Type.navigationBars()).bottom;
            int ime = insets.getInsets(android.view.WindowInsets.Type.ime()).bottom;
            return Math.max(nav, ime);
        }
        static int topInset(android.view.WindowInsets insets) {
            return insets.getInsets(android.view.WindowInsets.Type.statusBars()).top;
        }
        static int imeBottom(android.view.WindowInsets insets) {
            return insets.getInsets(android.view.WindowInsets.Type.ime()).bottom;
        }
    }

    @Override
    public void onBackPressed() {
        if (!popScreen()) super.onBackPressed();
    }
}
