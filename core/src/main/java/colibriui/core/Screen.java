package colibriui.core;

/**
 * Una pantalla del framework: un objeto con su propio estado que sabe
 * construir su arbol de {@link Component}. NO es una Activity: el host
 * unico (AndroidHost) muestra una pila de Screens (ver Navigator).
 *
 * <p>Contrato de recomposicion: en {@link #onMount(Runnable)} la pantalla
 * observa sus {@link State} con el callback de rebuild que le pasa el host.
 * Ejemplo:
 * <pre>{@code
 * public final class CounterScreen extends Screen {
 *     private final State<Integer> count = State.of(0);
 *     @Override public void onMount(Runnable rebuild) { count.observe(rebuild); }
 *     @Override public Component build() { ... count.get() ... }
 * }
 * }</pre>
 */
public abstract class Screen {
    /** Se invoca una vez cuando la pantalla entra en la pila (push/root) o
     *  se selecciona su pestana por primera vez. */
    public void onMount(Runnable rebuild) { /* por defecto: sin estado */ }

    /** La pantalla pasa a ser visible (push, vuelta tras un pop, o su
     *  pestana se selecciona). Ideal para arrancar trabajo visible:
     *  sensores, camara, videos, timers de UI. */
    public void onShown() { /* por defecto: nada */ }

    /** La pantalla deja de ser visible (se empuja otra encima, se sale de
     *  su pestana, o va a salir de la pila). Ideal para soltar lo visible:
     *  cerrar sensores, pausar videos. */
    public void onHidden() { /* por defecto: nada */ }

    /** La pantalla sale definitivamente de la pila (pop/replace). Liberar
     *  recursos permanentes aqui. */
    public void onUnmount() { /* por defecto: nada */ }

    /** Construye el arbol de componentes actual de la pantalla. */
    public abstract Component build();
}
