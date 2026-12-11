package colibriui.cli.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.yaml.snakeyaml.Yaml;

/**
 * Lectura/escritura de {@code colibri.yaml} con SnakeYAML en modo mapa.
 * Se construye el record a mano (sin bean-magic) para que el formato sea
 * estable y las claves desconocidas no tumben la carga.
 */
public final class ConfigLoader {

    public static final String FILE = "colibri.yaml";

    private ConfigLoader() {}

    @SuppressWarnings("unchecked")
    public static ColibriConfig load(Path projectRoot) {
        Path p = projectRoot.resolve(FILE);
        if (!Files.exists(p)) {
            throw new IllegalStateException(
                "No se encontro " + FILE + " en " + projectRoot.toAbsolutePath() +
                "\n¿Estas dentro de un proyecto colibriUI? Ejecuta `colibri create <nombre>` primero.");
        }
        Map<String, Object> root;
        try (var in = Files.newInputStream(p)) {
            Object loaded = new Yaml().load(in);
            if (!(loaded instanceof Map)) throw new IllegalStateException(FILE + " no tiene formato valido (se esperaba un mapa YAML).");
            root = (Map<String, Object>) loaded;
        } catch (IOException e) {
            throw new IllegalStateException("Error leyendo " + FILE + ": " + e.getMessage(), e);
        }

        String name = str(root, "name", "app");
        String version = str(root, "version", "1.0.0");
        String org = str(root, "org", "com.example");

        Map<String, Object> androidMap = child(root, "android");
        int minSdk = intVal(androidMap, "minSdk", 24);
        int targetSdk = intVal(androidMap, "targetSdk", 36);
        int compileSdk = intVal(androidMap, "compileSdk", targetSdk);
        String appId = str(androidMap, "applicationId", org + "." + name);
        List<String> permissions = strList(androidMap.get("permissions"));

        Map<String, Object> themeMap = child(root, "theme");
        String themeEntry = str(themeMap, "entry", null);

        List<String> deps = strList(root.get("dependencies"));

        Map<String, Object> buildMap = child(root, "build");
        int javaVersion = intVal(buildMap, "javaVersion", 21);
        boolean kotlinInterop = boolVal(buildMap, "kotlinInterop", false);
        ColibriConfig.Build.Signing signing = null;
        Map<String, Object> signingMap = child(buildMap, "signing");
        if (!signingMap.isEmpty()) {
            signing = new ColibriConfig.Build.Signing(
                str(signingMap, "storeFile", null),
                str(signingMap, "storePasswordEnv", null),
                str(signingMap, "keyAlias", null),
                str(signingMap, "keyPasswordEnv", null));
        }

        return new ColibriConfig(
            name, version, org,
            new ColibriConfig.Android(minSdk, targetSdk, compileSdk, appId, permissions),
            new ColibriConfig.ThemeConfig(themeEntry),
            deps,
            new ColibriConfig.Build(javaVersion, kotlinInterop, signing)
        );
    }

    public static void save(Path projectRoot, ColibriConfig cfg) {
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("name", cfg.name());
        root.put("version", cfg.version());
        root.put("org", cfg.org());

        Map<String, Object> android = new LinkedHashMap<>();
        android.put("minSdk", cfg.android().minSdk());
        android.put("targetSdk", cfg.android().targetSdk());
        android.put("compileSdk", cfg.android().compileSdk());
        android.put("applicationId", cfg.android().applicationId());
        android.put("permissions", new ArrayList<>(cfg.android().permissions()));
        root.put("android", android);

        Map<String, Object> theme = new LinkedHashMap<>();
        theme.put("entry", cfg.theme() == null ? null : cfg.theme().entry());
        root.put("theme", theme);

        root.put("dependencies", new ArrayList<>(cfg.dependencies() == null ? List.of() : cfg.dependencies()));

        Map<String, Object> build = new LinkedHashMap<>();
        build.put("javaVersion", cfg.build().javaVersion());
        build.put("kotlinInterop", cfg.build().kotlinInterop());
        if (cfg.build().signing() != null && cfg.build().signing().storeFile() != null) {
            Map<String, Object> signing = new LinkedHashMap<>();
            signing.put("storeFile", cfg.build().signing().storeFile());
            signing.put("storePasswordEnv", cfg.build().signing().storePasswordEnv());
            signing.put("keyAlias", cfg.build().signing().keyAlias());
            signing.put("keyPasswordEnv", cfg.build().signing().keyPasswordEnv());
            build.put("signing", signing);
        }
        root.put("build", build);

        try {
            Files.writeString(projectRoot.resolve(FILE), new Yaml().dump(root));
        } catch (IOException e) {
            throw new IllegalStateException("Error escribiendo " + FILE, e);
        }
    }

    /** Busca hacia arriba desde {@code start} hasta encontrar colibri.yaml. */
    public static Path findProjectRoot(Path start) {
        Path current = start.toAbsolutePath();
        while (current != null) {
            if (Files.exists(current.resolve(FILE))) return current;
            current = current.getParent();
        }
        throw new IllegalStateException(
            "No estas dentro de un proyecto colibriUI (no se encontro " + FILE + ").");
    }

    // ---------- helpers de mapa ----------

    @SuppressWarnings("unchecked")
    private static Map<String, Object> child(Map<String, Object> map, String key) {
        Object v = map.get(key);
        return v instanceof Map ? (Map<String, Object>) v : Map.of();
    }

    private static String str(Map<String, Object> map, String key, String def) {
        Object v = map.get(key);
        return v == null ? def : v.toString();
    }

    private static int intVal(Map<String, Object> map, String key, int def) {
        Object v = map.get(key);
        if (v instanceof Number n) return n.intValue();
        if (v instanceof String s) { try { return Integer.parseInt(s.trim()); } catch (NumberFormatException ignored) { } }
        return def;
    }

    private static boolean boolVal(Map<String, Object> map, String key, boolean def) {
        Object v = map.get(key);
        return v instanceof Boolean b ? b : def;
    }

    private static List<String> strList(Object v) {
        if (v instanceof List<?> list) {
            List<String> out = new ArrayList<>();
            for (Object o : list) if (o != null) out.add(o.toString());
            return List.copyOf(out);
        }
        return List.of();
    }
}
