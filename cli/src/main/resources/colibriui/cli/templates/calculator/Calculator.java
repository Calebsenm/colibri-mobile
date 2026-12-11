package __PACKAGE__;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import colibriui.core.State;

/**
 * Motor de calculo de la calculadora. Sin UI, sin Android: Java puro.
 * Expone State observables que la pantalla consume y observa.
 * Testeable con JUnit sin emulador.
 *
 * Pulido incluido: historial de operaciones (State, ultimas 20),
 * backspace, limite de 12 digitos de entrada y formato sin artefactos
 * de coma flotante (0.1 + 0.2 = 0.3, no 0.30000000000000004).
 */
public final class Calculator {

    private static final int MAX_HISTORY = 20;
    private static final int MAX_DIGITS = 12;

    private final State<String> display = State.of("0");
    private final State<String> expression = State.of("");
    private final State<List<String>> history = State.of(List.of());

    private String pendingOperator;
    private double accumulator;
    private boolean resetOnNextDigit;

    // ---------- API publica ----------

    public State<String> display()          { return display; }
    public State<String> expression()       { return expression; }
    public State<List<String>> history()    { return history; }

    public void digit(int d) {
        String current = display.get();
        if (resetOnNextDigit || current.equals("0") || current.equals("Error")) {
            display.set(String.valueOf(d));
            resetOnNextDigit = false;
            return;
        }
        if (countDigits(current) >= MAX_DIGITS) return;
        display.set(current + d);
    }

    public void decimal() {
        if (resetOnNextDigit || display.get().equals("Error")) {
            display.set("0.");
            resetOnNextDigit = false;
            return;
        }
        if (!display.get().contains(".")) {
            display.set(display.get() + ".");
        }
    }

    public void backspace() {
        String cur = display.get();
        if (cur.equals("Error")) { display.set("0"); return; }
        if (resetOnNextDigit) { display.set("0"); resetOnNextDigit = false; return; }
        if (cur.length() <= 1 || (cur.length() == 2 && cur.startsWith("-"))) {
            display.set("0");
        } else {
            String cut = cur.substring(0, cur.length() - 1);
            display.set(cut.equals("-") ? "0" : cut);
        }
    }

    public void operator(String op) {
        if (display.get().equals("Error")) return;
        // Si ya hay una operacion pendiente y el usuario escribio el segundo
        // numero, se evalua primero (12 + 8 + ... encadena).
        if (pendingOperator != null && !resetOnNextDigit) {
            equals();
            if (display.get().equals("Error")) return;
        }
        accumulator = parseOrZero(display.get());
        pendingOperator = op;
        expression.set(display.get() + " " + symbol(op));
        resetOnNextDigit = true;
    }

    public void equals() {
        if (pendingOperator == null) return;
        double current = parseOrZero(display.get());
        double result = switch (pendingOperator) {
            case "+" -> accumulator + current;
            case "-" -> accumulator - current;
            case "*" -> accumulator * current;
            case "/" -> current == 0 ? Double.NaN : accumulator / current;
            default  -> current;
        };
        String entry = format(accumulator) + " " + symbol(pendingOperator) + " "
            + format(current) + " = " + format(result);
        List<String> updated = new ArrayList<>(history.get().size() + 1);
        updated.add(entry);
        updated.addAll(history.get());
        while (updated.size() > MAX_HISTORY) updated.remove(updated.size() - 1);
        history.set(List.copyOf(updated));

        display.set(format(result));
        expression.set("");
        pendingOperator = null;
        accumulator = result;
        resetOnNextDigit = true;
    }

    public void clear() {
        display.set("0");
        expression.set("");
        pendingOperator = null;
        accumulator = 0;
        resetOnNextDigit = false;
    }

    public void clearHistory() {
        history.set(List.of());
    }

    public void negate() {
        String cur = display.get();
        if (cur.equals("0") || cur.equals("Error")) return;
        display.set(cur.startsWith("-") ? cur.substring(1) : "-" + cur);
    }

    public void percent() {
        if (display.get().equals("Error")) return;
        display.set(format(parseOrZero(display.get()) / 100.0));
    }

    // ---------- helpers ----------

    private static String symbol(String op) {
        return switch (op) {
            case "*" -> "×";
            case "/" -> "÷";
            case "-" -> "−";
            default  -> op;
        };
    }

    private static int countDigits(String s) {
        int n = 0;
        for (int i = 0; i < s.length(); i++) if (Character.isDigit(s.charAt(i))) n++;
        return n;
    }

    private static double parseOrZero(String s) {
        try { return Double.parseDouble(s); } catch (RuntimeException e) { return 0; }
    }

    private static String format(double v) {
        if (Double.isNaN(v) || Double.isInfinite(v)) return "Error";
        if (Math.abs(v) >= 1e15) return String.valueOf(v); // notacion cientifica llegado el caso
        // 10 decimales maximo y sin ceros finales: limpia artefactos binarios.
        return BigDecimal.valueOf(v)
            .setScale(10, RoundingMode.HALF_UP)
            .stripTrailingZeros()
            .toPlainString();
    }
}
