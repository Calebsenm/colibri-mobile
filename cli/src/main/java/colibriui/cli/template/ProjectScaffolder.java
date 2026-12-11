package colibriui.cli.template;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

import colibriui.cli.config.ColibriConfig;

/** Genera la estructura completa de un proyecto colibriUI en disco. */
public final class ProjectScaffolder {
    private ProjectScaffolder() {}

    public static void scaffold(Path root, ColibriConfig cfg, String template) throws IOException {
        String pkg = cfg.android().applicationId();
        String pkgPath = pkg.replace('.', '/');

        Path javaDir = root.resolve("app/src/main/java/" + pkgPath);
        Path resValues = root.resolve("app/src/main/res/values");
        Path resDrawable = root.resolve("app/src/main/res/drawable");
        Files.createDirectories(javaDir);
        Files.createDirectories(resValues);
        Files.createDirectories(resDrawable);
        Files.createDirectories(root.resolve("libs"));

        Files.writeString(javaDir.resolve("MainActivity.java"),
            Templates.MAIN_ACTIVITY.formatted(pkg));

        if ("calculator".equals(template)) {
            // Plantilla completa empaquetada como recursos: Calculator + HomeScreen
            // pulida + AppTheme oscuro. Una sola orden -> app funcional.
            Files.writeString(javaDir.resolve("Calculator.java"), loadCalculatorTemplate("Calculator.java", pkg));
            Files.writeString(javaDir.resolve("HomeScreen.java"), loadCalculatorTemplate("HomeScreen.java", pkg));
            Files.writeString(javaDir.resolve("AppTheme.java"), loadCalculatorTemplate("AppTheme.java", pkg));
        } else {
            String home = switch (template) {
                case "blank" -> Templates.HOME_BLANK.formatted(pkg);
                case "list"  -> Templates.HOME_LIST.formatted(pkg);
                default      -> Templates.HOME_COUNTER.formatted(pkg);
            };
            Files.writeString(javaDir.resolve("HomeScreen.java"), home);
            Files.writeString(javaDir.resolve("AppTheme.java"),
                Templates.APP_THEME.formatted(pkg));
        }

        String permissions = cfg.android().permissions().isEmpty() ? "" :
            cfg.android().permissions().stream()
                .map(p -> "    <uses-permission android:name=\"android.permission." + p + "\" />")
                .collect(Collectors.joining("\n"));
        Files.writeString(root.resolve("app/src/main/AndroidManifest.xml"),
            Templates.MANIFEST.formatted(pkg, permissions));

        Files.writeString(resValues.resolve("strings.xml"),
            Templates.STRINGS.formatted(cfg.name()));
        Files.writeString(resValues.resolve("themes.xml"), Templates.THEMES_XML);

        Files.writeString(resDrawable.resolve("ic_launcher.xml"), Templates.LAUNCHER_ICON);

        Files.writeString(root.resolve(".gitignore"), Templates.GITIGNORE);
        Files.writeString(root.resolve("README.md"), Templates.PROJECT_README.formatted(cfg.name()));
    }

    /** Copia los jars del framework a {@code <root>/libs/}. Devuelve cuantos copio (0 si no estan disponibles). */
    public static int copyFrameworkJars(Path root, List<Path> jars) throws IOException {
        Path libs = root.resolve("libs");
        Files.createDirectories(libs);
        int copied = 0;
        for (Path jar : jars) {
            Path target = libs.resolve(jar.getFileName().toString());
            if (!Files.exists(target)) {
                Files.copy(jar, target);
                copied++;
            }
        }
        return copied;
    }

    /** Carga una plantilla de recurso de la calculadora y sustituye el paquete. */
    private static String loadCalculatorTemplate(String fileName, String pkg) throws IOException {
        String path = "/colibriui/cli/templates/calculator/" + fileName;
        try (var in = ProjectScaffolder.class.getResourceAsStream(path)) {
            if (in == null) throw new IOException("Recurso de plantilla no encontrado: " + path);
            return new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8)
                .replace("__PACKAGE__", pkg);
        }
    }

    public static String sanitize(String s) {
        return s.replaceAll("[^a-zA-Z0-9_]", "_").toLowerCase();
    }
}
