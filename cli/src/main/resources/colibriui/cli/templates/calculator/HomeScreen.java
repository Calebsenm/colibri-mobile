package __PACKAGE__;

import static colibriui.theme.Colors.*;
import static colibriui.theme.StyleBuilders.*;
import static colibriui.widgets.UI.*;

import java.util.List;

import colibriui.core.Alignment;
import colibriui.core.Color;
import colibriui.core.Component;
import colibriui.core.Screen;
import colibriui.core.State;
import colibriui.core.Style;

/**
 * Calculadora pulida: solo estructura. Cero logica (vive en Calculator),
 * cero findViewById, cero setText.
 *
 * Pulidos de UI:
 * - Resultado con fuente que se encoge segun la longitud (48 -> 36 -> 28).
 * - Separador de miles en el display (1,234,567.5).
 * - Expresion con alto reservado (la pantalla no salta al aparecer).
 * - Historial desplegable de las ultimas operaciones (State en Calculator).
 * - Tocar el resultado niega el signo (sustituye a la tecla ±, ahora ⌫).
 */
public final class HomeScreen extends Screen {

    private final Calculator calc = new Calculator();
    private final AppTheme theme = new AppTheme();
    private final State<Boolean> historyOpen = State.of(false);

    @Override
    public void onMount(Runnable rebuild) {
        calc.display().observe(rebuild);
        calc.expression().observe(rebuild);
        calc.history().observe(rebuild);
        historyOpen.observe(rebuild);
    }

    @Override
    public Component build() {
        return Screen(
            Header("Calculadora"),
            Column(
                DisplayArea(),
                HistorySection(),
                Spacer(),
                Keypad(),
                Gap(48) // margen inferior: edge-to-edge deja la ultima fila bajo la barra de gestos
            )
        );
    }

    // ============================================================
    // DISPLAY: expresion pequena + resultado grande (encoge si crece)
    // ============================================================
    private Component DisplayArea() {
        String raw = calc.display().get();
        return Column(
            // Spacer empuja la expresion a la derecha (el TextView mide solo su texto);
            // altura reservada de 30dp para que la pantalla no salte al aparecer.
            Row(
                Spacer(),
                Body(formatExpression(calc.expression().get()))
                    .style(theme.expression().height(30))
            ),
            Gap(4),
            Display(formatDisplay(raw)).style(resultStyleFor(raw))
        ).style(Style.empty().pad(16).bg(Color.hex("#000000")))
         .onClick(calc::negate); // tocar el resultado cambia el signo
    }

    private Style resultStyleFor(String raw) {
        int len = raw.replace("-", "").replace(".", "").length();
        if (len <= 7)  return theme.result();                                            // 48sp
        if (len <= 11) return font(36, true, Alignment.END).fg(WHITE);
        return font(28, true, Alignment.END).fg(WHITE);
    }

    // ============================================================
    // HISTORIAL: desplegable con las ultimas operaciones
    // ============================================================
    private Component HistorySection() {
        boolean open = historyOpen.get();
        Component toggleRow = Row(
            Spacer(),
            Ghost(open ? "Ocultar historial" : "Historial",
                () -> historyOpen.update(v -> !v))
                .style(Style.empty().font(14).fg(GRAY_LIGHT)),
            open && !calc.history().get().isEmpty()
                ? Ghost("Borrar", calc::clearHistory).style(Style.empty().font(14).fg(GRAY_LIGHT))
                : Body("")
        );
        if (!open) return toggleRow;

        List<String> entries = calc.history().get();
        Component panel;
        if (entries.isEmpty()) {
            panel = Body("Sin operaciones todavia")
                .style(Style.empty().font(14).fg(GRAY));
        } else {
            Component[] rows = new Component[entries.size()];
            for (int i = 0; i < entries.size(); i++) {
                // Spacer empuja el texto a la derecha (el TextView mide solo su texto).
                rows[i] = Row(
                    Spacer(),
                    Body(entries.get(i)).style(Style.empty().font(16).fg(GRAY_LIGHT))
                );
            }
            panel = Scroll(Column(rows)).style(Style.empty().height(110));
        }
        return Column(toggleRow, Gap(4), panel).padding(16, 4);
    }

    // ============================================================
    // TECLADO: 5 filas, teclas con flex (el 0 ocupa doble)
    // ============================================================
    private Component Keypad() {
        return Column(
            Row(
                KeyAction("C", calc::clear),
                Gap(10),
                KeyAction("⌫", calc::backspace),
                Gap(10),
                KeyAction("%", calc::percent),
                Gap(10),
                KeyOp("÷", () -> calc.operator("/"))
            ),
            Gap(10),
            Row(
                KeyNum("7", () -> calc.digit(7)),
                Gap(10),
                KeyNum("8", () -> calc.digit(8)),
                Gap(10),
                KeyNum("9", () -> calc.digit(9)),
                Gap(10),
                KeyOp("×", () -> calc.operator("*"))
            ),
            Gap(10),
            Row(
                KeyNum("4", () -> calc.digit(4)),
                Gap(10),
                KeyNum("5", () -> calc.digit(5)),
                Gap(10),
                KeyNum("6", () -> calc.digit(6)),
                Gap(10),
                KeyOp("−", () -> calc.operator("-"))
            ),
            Gap(10),
            Row(
                KeyNum("1", () -> calc.digit(1)),
                Gap(10),
                KeyNum("2", () -> calc.digit(2)),
                Gap(10),
                KeyNum("3", () -> calc.digit(3)),
                Gap(10),
                KeyOp("+", () -> calc.operator("+"))
            ),
            Gap(10),
            Row(
                KeyNum("0", () -> calc.digit(0), 2),
                Gap(10),
                KeyNum(".", calc::decimal),
                Gap(10),
                KeyEq("=", calc::equals)
            )
        ).style(Style.empty().pad(12));
    }

    // ============================================================
    // HELPERS LOCALES: variantes semanticas propias de esta app.
    // ============================================================

    private Component KeyNum(String label, Runnable action) {
        return Expanded(Ghost(label, action).style(theme.keyNumber()));
    }

    private Component KeyNum(String label, Runnable action, int flex) {
        return Expanded(Ghost(label, action).style(theme.keyNumber()), flex);
    }

    private Component KeyOp(String label, Runnable action) {
        return Expanded(Ghost(label, action).style(theme.keyOp()));
    }

    private Component KeyAction(String label, Runnable action) {
        return Expanded(Ghost(label, action).style(theme.keyAction()));
    }

    private Component KeyEq(String label, Runnable action) {
        return Expanded(Ghost(label, action).style(theme.keyEquals()));
    }

    // ============================================================
    // FORMATO de presentacion (la logica guarda el numero crudo)
    // ============================================================

    /** "1234567.5" -> "1,234,567.5"; "Error" y notacion cientifica pasan intactos. */
    private static String formatDisplay(String raw) {
        if (raw.equals("Error") || raw.contains("E") || raw.contains("e")) return raw;
        boolean negative = raw.startsWith("-");
        String s = negative ? raw.substring(1) : raw;
        int dot = s.indexOf('.');
        String intPart = dot >= 0 ? s.substring(0, dot) : s;
        String frac = dot >= 0 ? s.substring(dot) : "";
        StringBuilder grouped = new StringBuilder();
        int n = intPart.length();
        for (int i = 0; i < n; i++) {
            if (i > 0 && (n - i) % 3 == 0) grouped.append(',');
            grouped.append(intPart.charAt(i));
        }
        return (negative ? "-" : "") + grouped + frac;
    }

    /** Formatea el primer numero de la expresion: "1234 +" -> "1,234 +". */
    private static String formatExpression(String expr) {
        if (expr.isBlank()) return " ";
        int space = expr.indexOf(' ');
        if (space < 0) return formatDisplay(expr);
        return formatDisplay(expr.substring(0, space)) + expr.substring(space);
    }
}
