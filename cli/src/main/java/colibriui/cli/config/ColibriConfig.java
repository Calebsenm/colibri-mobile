package colibriui.cli.config;

import java.util.List;

/**
 * Modelo tipado de {@code colibri.yaml}, la unica fuente de verdad de un proyecto.
 *
 * <pre>{@code
 * name: mi_app
 * version: 1.0.0
 * org: com.example
 * android:
 *   minSdk: 24
 *   targetSdk: 36
 *   compileSdk: 36
 *   applicationId: com.example.mi_app
 *   permissions: [INTERNET]
 * theme:
 *   entry: com.example.mi_app.AppTheme
 * dependencies: []
 * build:
 *   javaVersion: 21
 *   kotlinInterop: false
 * }</pre>
 */
public record ColibriConfig(
    String name,
    String version,
    String org,
    Android android,
    ThemeConfig theme,
    List<String> dependencies,
    Build build
) {
    public record Android(
        int minSdk, int targetSdk, int compileSdk,
        String applicationId,
        List<String> permissions
    ) {
        public Android {
            permissions = permissions == null ? List.of() : List.copyOf(permissions);
        }
    }

    public record ThemeConfig(String entry) {}

    public record Build(int javaVersion, boolean kotlinInterop, Signing signing) {
        /** Firma de release: ruta al keystore y NOMBRES de variables de entorno con las contraseñas (nunca en texto plano). */
        public record Signing(String storeFile, String storePasswordEnv, String keyAlias, String keyPasswordEnv) {}
    }

    /** Config por defecto sensata para un proyecto nuevo. */
    public static ColibriConfig defaults(String name, String org, String applicationId, String themeEntry, int minSdk) {
        return new ColibriConfig(
            name, "1.0.0", org,
            new Android(minSdk, 36, 36, applicationId, List.of("INTERNET")),
            new ThemeConfig(themeEntry),
            List.of(),
            new Build(21, false, null)
        );
    }
}
