package colibriui.cli.ui;

/** Salida con colores estilo Flutter: checkmarks, pasos y advertencias. Respeta NO_COLOR. */
public final class Console {

    private static final String RESET  = "\033[0m";
    private static final String BOLD   = "\033[1m";
    private static final String RED    = "\033[31m";
    private static final String GREEN  = "\033[32m";
    private static final String YELLOW = "\033[33m";
    private static final String BLUE   = "\033[34m";
    private static final String CYAN   = "\033[36m";
    private static final String GRAY   = "\033[90m";

    private static final boolean NO_COLOR = System.getenv("NO_COLOR") != null;

    private Console() {}

    private static String wrap(String code, String s) {
        return NO_COLOR ? s : code + s + RESET;
    }

    public static void info(String s)    { System.out.println(s); }
    public static void step(String s)    { System.out.println(wrap(CYAN, "→ ") + s); }
    public static void success(String s) { System.out.println(wrap(GREEN, "✓ ") + s); }
    public static void warn(String s)    { System.out.println(wrap(YELLOW, "⚠ ") + s); }
    public static void error(String s)   { System.err.println(wrap(RED, "✗ ") + s); }
    public static void dim(String s)     { System.out.println(wrap(GRAY, s)); }
    public static void bold(String s)    { System.out.println(wrap(BOLD, s)); }

    public static void header(String s) {
        System.out.println();
        System.out.println(wrap(BOLD + BLUE, s));
        System.out.println(wrap(GRAY, "─".repeat(Math.min(s.length(), 60))));
    }

    public static void nextSteps(String... steps) {
        System.out.println();
        System.out.println(wrap(BOLD, "Próximos pasos:"));
        for (String s : steps) {
            if (s.isBlank()) { System.out.println(); continue; }
            System.out.println("  " + wrap(CYAN, "• ") + s);
        }
        System.out.println();
    }
}
