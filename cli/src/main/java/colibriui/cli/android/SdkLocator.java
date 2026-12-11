package colibriui.cli.android;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.Optional;
import java.util.Properties;
import java.util.stream.Stream;

/** Encuentra el Android SDK y sus herramientas (adb, build-tools, platforms). */
public final class SdkLocator {
    private SdkLocator() {}

    /** SDK desde ANDROID_HOME/ANDROID_SDK_ROOT, o la ruta por defecto del SO. */
    public static Optional<Path> androidHome() {
        String env = System.getenv("ANDROID_HOME");
        if (env == null) env = System.getenv("ANDROID_SDK_ROOT");
        if (env != null && Files.isDirectory(Path.of(env))) return Optional.of(Path.of(env));

        Path def = switch (osName()) {
            case "mac"   -> Path.of(System.getProperty("user.home"), "Library/Android/sdk");
            case "win"   -> System.getenv("LOCALAPPDATA") != null
                ? Path.of(System.getenv("LOCALAPPDATA"), "Android", "Sdk") : null;
            case "linux" -> Path.of(System.getProperty("user.home"), "Android/Sdk");
            default -> null;
        };
        return def != null && Files.isDirectory(def) ? Optional.of(def) : Optional.empty();
    }

    /** Como {@link #androidHome()} pero honrando {@code sdk.dir} de local.properties del proyecto. */
    public static Optional<Path> androidHome(Path projectRoot) {
        if (projectRoot != null) {
            Path propsFile = projectRoot.resolve("local.properties");
            if (Files.exists(propsFile)) {
                Properties props = new Properties();
                try (var in = Files.newInputStream(propsFile)) {
                    props.load(in);
                    String dir = props.getProperty("sdk.dir");
                    if (dir != null && Files.isDirectory(Path.of(dir))) return Optional.of(Path.of(dir));
                } catch (IOException ignored) { }
            }
        }
        return androidHome();
    }

    public static Optional<Path> adb() {
        return adb(null);
    }

    public static Optional<Path> adb(Path projectRoot) {
        return androidHome(projectRoot)
            .map(sdk -> sdk.resolve("platform-tools").resolve(isWindows() ? "adb.exe" : "adb"))
            .filter(Files::exists);
    }

    /** Directorio de build-tools con version mas alta (aapt2, d8, zipalign, apksigner). */
    public static Optional<Path> latestBuildTools(Path sdkHome) {
        Path dir = sdkHome.resolve("build-tools");
        if (!Files.isDirectory(dir)) return Optional.empty();
        try (Stream<Path> s = Files.list(dir)) {
            return s.filter(Files::isDirectory)
                .max(Comparator.comparing(p -> parseVersion(p.getFileName().toString())));
        } catch (IOException e) {
            return Optional.empty();
        }
    }

    /** android.jar de la plataforma indicada (o la mas alta disponible). */
    public static Optional<Path> platformJar(Path sdkHome, int compileSdk) {
        Path jar = sdkHome.resolve("platforms").resolve("android-" + compileSdk).resolve("android.jar");
        if (Files.exists(jar)) return Optional.of(jar);
        Path platforms = sdkHome.resolve("platforms");
        if (!Files.isDirectory(platforms)) return Optional.empty();
        try (Stream<Path> s = Files.list(platforms)) {
            return s.filter(Files::isDirectory)
                .max(Comparator.comparing(p -> parseVersion(p.getFileName().toString().replaceFirst("^android-", ""))))
                .map(p -> p.resolve("android.jar"))
                .filter(Files::exists);
        } catch (IOException e) {
            return Optional.empty();
        }
    }

    private static long parseVersion(String s) {
        try {
            String[] parts = s.replaceAll("[^0-9.]", "").split("\\.");
            long v = 0;
            for (String p : parts) {
                if (p.isEmpty()) continue;
                v = v * 1000 + Long.parseLong(p);
            }
            return v;
        } catch (RuntimeException e) { return 0; }
    }

    public static String osName() {
        String os = System.getProperty("os.name", "").toLowerCase();
        if (os.contains("mac")) return "mac";
        if (os.contains("win")) return "win";
        return "linux";
    }

    public static boolean isWindows() { return osName().equals("win"); }

    /** Nombre de un ejecutable de build-tools para el SO actual. */
    public static String exe(String name) {
        if (!isWindows()) return name;
        return name.endsWith(".exe") ? name : name + ".exe";
    }
}
