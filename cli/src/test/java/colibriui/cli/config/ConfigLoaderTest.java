package colibriui.cli.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConfigLoaderTest {

    @TempDir
    Path tempDir;

    @Test
    void saveAndLoadRoundTrip() {
        ColibriConfig cfg = ColibriConfig.defaults("mi_app", "com.acme", "com.acme.mi_app", "com.acme.mi_app.AppTheme", 26);
        ConfigLoader.save(tempDir, cfg);

        ColibriConfig loaded = ConfigLoader.load(tempDir);
        assertEquals("mi_app", loaded.name());
        assertEquals("com.acme", loaded.org());
        assertEquals(26, loaded.android().minSdk());
        assertEquals(36, loaded.android().targetSdk());
        assertEquals("com.acme.mi_app", loaded.android().applicationId());
        assertEquals(List.of("INTERNET"), loaded.android().permissions());
        assertEquals("com.acme.mi_app.AppTheme", loaded.theme().entry());
        assertEquals(List.of(), loaded.dependencies());
        assertEquals(21, loaded.build().javaVersion());
    }

    @Test
    void loadAppliesDefaultsForMissingOptionalKeys() throws Exception {
        Files.writeString(tempDir.resolve("colibri.yaml"), """
            name: mini
            org: com.mini
            """);
        ColibriConfig loaded = ConfigLoader.load(tempDir);
        assertEquals("mini", loaded.name());
        assertEquals(24, loaded.android().minSdk());
        assertEquals("com.mini.mini", loaded.android().applicationId());
        assertEquals(List.of(), loaded.android().permissions());
    }

    @Test
    void findProjectRootWalksUpwards() throws Exception {
        Path nested = tempDir.resolve("a/b/c");
        Files.createDirectories(nested);
        ConfigLoader.save(tempDir, ColibriConfig.defaults("x", "com.x", "com.x.x", "com.x.x.AppTheme", 24));
        assertEquals(tempDir, ConfigLoader.findProjectRoot(nested));
    }

    @Test
    void savedYamlContainsExpectedKeys() throws Exception {
        ConfigLoader.save(tempDir, ColibriConfig.defaults("demo", "com.example", "com.example.demo", "com.example.demo.AppTheme", 24));
        String yaml = Files.readString(tempDir.resolve("colibri.yaml"));
        assertTrue(yaml.contains("name: demo"));
        assertTrue(yaml.contains("applicationId: com.example.demo"));
        assertTrue(yaml.contains("minSdk: 24"));
    }
}
