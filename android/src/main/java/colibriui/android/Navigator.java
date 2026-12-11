package colibriui.android;

import java.util.Objects;

import colibriui.core.Screen;

/**
 * Navegacion imperativo sobre la pila de pantallas del {@link AndroidHost} activo.
 *
 * <pre>{@code
 * Primary("Ver detalle", () -> Navigator.push(new DetailScreen(id)));
 * Ghost("Volver", Navigator::pop);
 * Navigator.replace(new LoginScreen()); // tras logout
 * Navigator.popToRoot();                // de vuelta al home
 * }</pre>
 *
 * <p>Las pantallas son objetos {@link Screen} (no Activities): el host
 * reconstruye el arbol con la pantalla en la cima de la pila.
 */
public final class Navigator {
    private static volatile AndroidHost host;

    private Navigator() {}

    static void bind(AndroidHost h) { host = h; }

    private static AndroidHost host() {
        AndroidHost h = host;
        if (h == null) throw new IllegalStateException(
            "Navigator sin host: ninguna AndroidHost ha ejecutado onCreate todavia.");
        return h;
    }

    /** Apila una nueva pantalla. */
    public static void push(Screen screen) {
        host().pushScreen(Objects.requireNonNull(screen, "screen"));
    }

    /** Desapila la actual. Devuelve false si ya estabas en la raiz. */
    public static boolean pop() { return host().popScreen(); }

    /** Reemplaza la pantalla actual (no queda en la pila). */
    public static void replace(Screen screen) {
        host().replaceScreen(Objects.requireNonNull(screen, "screen"));
    }

    /** Vuelve hasta la pantalla raiz. */
    public static void popToRoot() { host().popToRootScreen(); }

    /** Pantalla actual (cima de la pila), o null si el host usa build() directo. */
    public static Screen current() { return host().currentScreen(); }

    /** Activity del host activo (para Feedback/Toast/dialogos desde cualquier pantalla). */
    public static android.app.Activity activity() { return host(); }
}
