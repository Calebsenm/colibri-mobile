package colibriui.cli.template;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import colibriui.cli.config.ColibriConfig;

class ProjectScaffolderTest {

    @TempDir
    Path tempDir;

    private ColibriConfig cfg() {
        return ColibriConfig.defaults("mi_app", "com.acme", "com.acme.mi_app", "com.acme.mi_app.AppTheme", 24);
    }

    @Test
    void scaffoldsCounterProject() throws Exception {
        ProjectScaffolder.scaffold(tempDir, cfg(), "counter");

        String main = Files.readString(tempDir.resolve("app/src/main/java/com/acme/mi_app/MainActivity.java"));
        assertTrue(main.contains("package com.acme.mi_app;"));
        assertTrue(main.contains("extends AndroidHost"));

        String home = Files.readString(tempDir.resolve("app/src/main/java/com/acme/mi_app/HomeScreen.java"));
        assertTrue(home.contains("public final class HomeScreen extends Screen"));
        assertTrue(home.contains("count.observe(rebuild)"));

        String manifest = Files.readString(tempDir.resolve("app/src/main/AndroidManifest.xml"));
        assertTrue(manifest.contains("package=\"com.acme.mi_app\""));
        assertTrue(manifest.contains("android.permission.INTERNET"));
        assertTrue(manifest.contains(".MainActivity"));

        String strings = Files.readString(tempDir.resolve("app/src/main/res/values/strings.xml"));
        assertTrue(strings.contains(">mi_app<"));

        assertTrue(Files.exists(tempDir.resolve("app/src/main/res/drawable/ic_launcher.xml")));
        assertTrue(Files.exists(tempDir.resolve("README.md")));
    }

    @Test
    void blankTemplateDiffersFromCounter() throws Exception {
        ProjectScaffolder.scaffold(tempDir, cfg(), "blank");
        String home = Files.readString(tempDir.resolve("app/src/main/java/com/acme/mi_app/HomeScreen.java"));
        assertTrue(home.contains("Pantalla en blanco"));
    }

    @Test
    void listTemplateUsesIcons() throws Exception {
        ProjectScaffolder.scaffold(tempDir, cfg(), "list");
        String home = Files.readString(tempDir.resolve("app/src/main/java/com/acme/mi_app/HomeScreen.java"));
        assertTrue(home.contains("Icons.SETTINGS"));
        assertTrue(home.contains("Import") == false); // sanity: no texto suelto "Import"
    }

    @Test
    void appThemeExtendsThemeWithOverrides() throws Exception {
        ProjectScaffolder.scaffold(tempDir, cfg(), "counter");
        String theme = Files.readString(tempDir.resolve("app/src/main/java/com/acme/mi_app/AppTheme.java"));
        assertTrue(theme.contains("public final class AppTheme extends Theme"));
        assertTrue(theme.contains("public Style h1()"));
    }

    @Test
    void calculatorTemplateScaffoldsFullApp() throws Exception {
        ProjectScaffolder.scaffold(tempDir, cfg(), "calculator");
        String pkgDir = "app/src/main/java/com/acme/mi_app/";

        String calculator = Files.readString(tempDir.resolve(pkgDir + "Calculator.java"));
        assertTrue(calculator.contains("package com.acme.mi_app;"));
        assertTrue(calculator.contains("public final class Calculator"));
        assertTrue(calculator.contains("State<List<String>> history"));

        String home = Files.readString(tempDir.resolve(pkgDir + "HomeScreen.java"));
        assertTrue(home.contains("public final class HomeScreen extends Screen"));
        assertTrue(home.contains("Keypad()"));
        assertTrue(home.contains("formatDisplay"));

        String theme = Files.readString(tempDir.resolve(pkgDir + "AppTheme.java"));
        assertTrue(theme.contains("public Style keyNumber()"));
        assertTrue(theme.contains("public Style result()"));
    }

    @Test
    void sanitizeNormalizesNames() {
        assertEquals("mi_app", ProjectScaffolder.sanitize("Mi-App"));
        assertEquals("hola_mundo", ProjectScaffolder.sanitize("Hola Mundo"));
    }
}
