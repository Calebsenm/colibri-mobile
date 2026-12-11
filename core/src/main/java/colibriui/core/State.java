package colibriui.core;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.UnaryOperator;

/**
 * Estado observable. Cuando cambia, notifica a sus suscriptores
 * (AndroidHost registra uno para disparar la recomposicion).
 *
 * <p>Las notificaciones se ejecutan en el hilo que llama a {@link #set};
 * el host se encarga de saltar al UI thread. La lista de listeners es
 * segura para suscribir/describir mientras se notifica.
 */
public final class State<T> {
    private volatile T value;
    private final List<Runnable> listeners = new CopyOnWriteArrayList<>();

    private State(T initial) { this.value = initial; }

    public static <T> State<T> of(T initial) { return new State<>(initial); }

    public T get() { return value; }

    public void set(T newValue) {
        if (Objects.equals(value, newValue)) return;
        value = newValue;
        listeners.forEach(Runnable::run);
    }

    public void update(UnaryOperator<T> fn) { set(fn.apply(value)); }

    public void observe(Runnable listener) { listeners.add(Objects.requireNonNull(listener)); }
    public void unsubscribe(Runnable listener) { listeners.remove(listener); }
}
