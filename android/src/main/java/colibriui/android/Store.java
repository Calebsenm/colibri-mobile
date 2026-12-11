package colibriui.android;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.List;

import colibriui.core.State;

/**
 * Persistencia local sobre SharedPreferences: State observables que se
 * guardan solos al cambiar y conservan su valor entre reinicios de la app.
 *
 * <pre>{@code
 * Store store = Store.open(context, "pulse");
 * State<Boolean> notif = store.booleanState("notificaciones", true);
 * State<List<String>> history = store.stringListState("historial", List.of());
 * }</pre>
 */
public final class Store {
    private final SharedPreferences prefs;

    private Store(SharedPreferences prefs) {
        this.prefs = prefs;
    }

    public static Store open(Context ctx, String name) {
        return new Store(ctx.getSharedPreferences(name, Context.MODE_PRIVATE));
    }

    public State<String> stringState(String key, String def) {
        State<String> state = State.of(prefs.getString(key, def));
        state.observe(() -> prefs.edit().putString(key, state.get()).apply());
        return state;
    }

    public State<Boolean> booleanState(String key, boolean def) {
        State<Boolean> state = State.of(prefs.getBoolean(key, def));
        state.observe(() -> prefs.edit().putBoolean(key, Boolean.TRUE.equals(state.get())).apply());
        return state;
    }

    public State<Integer> intState(String key, int def) {
        State<Integer> state = State.of(prefs.getInt(key, def));
        state.observe(() -> prefs.edit().putInt(key, state.get() == null ? def : state.get()).apply());
        return state;
    }

    public State<Double> doubleState(String key, double def) {
        State<Double> state = State.of(Double.longBitsToDouble(prefs.getLong(
            key, Double.doubleToLongBits(def))));
        state.observe(() -> prefs.edit()
            .putLong(key, Double.doubleToLongBits(state.get() == null ? def : state.get())).apply());
        return state;
    }

    /** Lista de textos (codificada como JSONArray JSON). */
    public State<List<String>> stringListState(String key, List<String> def) {
        List<String> initial = def;
        String raw = prefs.getString(key, null);
        if (raw != null) {
            try {
                JSONArray arr = new JSONArray(raw);
                List<String> loaded = new ArrayList<>();
                for (int i = 0; i < arr.length(); i++) loaded.add(arr.optString(i, ""));
                initial = List.copyOf(loaded);
            } catch (Exception ignored) { }
        }
        State<List<String>> state = State.of(initial);
        state.observe(() -> {
            JSONArray arr = new JSONArray();
            if (state.get() != null) {
                for (String v : state.get()) arr.put(v);
            }
            prefs.edit().putString(key, arr.toString()).apply();
        });
        return state;
    }

    public void clear() {
        prefs.edit().clear().apply();
    }
}
