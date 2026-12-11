package colibriui.cli.commands;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeSet;
import java.util.concurrent.Callable;
import java.util.stream.Stream;

import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import colibriui.cli.android.Adb;
import colibriui.cli.android.SdkLocator;
import colibriui.cli.build.AndroidBuildPipeline;
import colibriui.cli.config.ColibriConfig;
import colibriui.cli.config.ConfigLoader;
import colibriui.cli.ui.Console;

/**
 * `colibri dev` — modo desarrollo con hot restart.
 *
 * Compila, instala y lanza; despues vigila las fuentes (app/src, manifest,
 * colibri.yaml) y ante cada cambio recompila, reinstala y relanza solo.
 * Sin Gradle ni demonios: polling cada 700ms con debounce de 400ms.
 * Ctrl+C para salir.
 */
@Command(name = "dev", description = "Modo desarrollo: vigila cambios y recompila/reinstala/relanza (hot restart).", mixinStandardHelpOptions = true)
public final class DevCommand implements Callable<Integer> {

    @Option(names = {"-d", "--device"}, description = "Serial del dispositivo (por defecto: primero online).")
    String deviceSerial;

    private record Watched(Path file, long mtime, long size) {}

    @Override
    public Integer call() throws Exception {
        Path root = ConfigLoader.findProjectRoot(Path.of("."));
        ColibriConfig cfg = ConfigLoader.load(root);

        String adbPath = SdkLocator.adb(root)
            .orElseThrow(() -> new IllegalStateException("No se encontro adb (configura ANDROID_HOME)."))
            .toString();
        Adb adb = new Adb(adbPath);
        Adb.Device target = pickDevice(adb);
        Console.success("Dispositivo: " + target.serial() + " (" + target.model() + ")");

        buildInstallLaunch(root, cfg, adb, target);
        Console.info("");
        Console.bold("Vigilando cambios… Ctrl+C para salir.");
        Console.dim("(fuentes: app/src, AndroidManifest.xml, colibri.yaml)");

        Map<Path, Watched> snapshot = scan(root);
        while (!Thread.currentThread().isInterrupted()) {
            Thread.sleep(700);
            Map<Path, Watched> now = scan(root);
            var changed = diff(snapshot, now);
            if (changed.isEmpty()) continue;

            // Debounce: esperar a que dejen de llegar cambios (guardar = varios writes).
            Map<Path, Watched> stable = now;
            try {
                Thread.sleep(400);
                Map<Path, Watched> again = scan(root);
                if (!diff(stable, again).isEmpty()) {
                    Thread.sleep(400);
                    again = scan(root);
                }
                stable = again;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }

            Console.info("");
            Console.step("Cambios detectados: " + String.join(", ", changed));
            try {
                cfg = ConfigLoader.load(root); // el yaml pudo cambiar
                buildInstallLaunch(root, cfg, adb, target);
            } catch (Exception e) {
                Console.error("Hot restart falló: " + e.getMessage());
                Console.dim("Sigue vigilando… corrige el error y guarda de nuevo.");
            }
            snapshot = stable;
        }
        return 0;
    }

    private void buildInstallLaunch(Path root, ColibriConfig cfg, Adb adb, Adb.Device target) throws Exception {
        Console.step("Compilando…");
        var result = AndroidBuildPipeline.build(root, cfg, false);
        if (!adb.install(target.serial(), result.apk())) {
            throw new IllegalStateException("Falló la instalación (adb install -r).");
        }
        // Relanzar limpio: matar el proceso anterior y arrancar la actividad.
        ProcessRunnerQuiet.forceStop(adb, target.serial(), cfg.android().applicationId());
        adb.launch(target.serial(), cfg.android().applicationId());
        Console.success("Hot restart listo en " + target.serial());
    }

    private Adb.Device pickDevice(Adb adb) {
        var online = adb.devices().stream().filter(Adb.Device::isOnline).toList();
        if (online.isEmpty()) {
            throw new IllegalStateException(
                "No hay dispositivos conectados. Inicia un emulador o conecta un teléfono con depuración USB.");
        }
        if (deviceSerial != null) {
            return online.stream().filter(d -> d.serial().equals(deviceSerial)).findFirst()
                .orElseThrow(() -> new IllegalStateException("Dispositivo no encontrado: " + deviceSerial));
        }
        return online.get(0);
    }

    // ---------- vigilancia (polling) ----------

    private Map<Path, Watched> scan(Path root) throws IOException {
        Map<Path, Watched> map = new LinkedHashMap<>();
        Path src = root.resolve("app/src");
        if (Files.isDirectory(src)) {
            try (Stream<Path> walk = Files.walk(src)) {
                for (Path p : walk.filter(Files::isRegularFile).toList()) {
                    map.put(p, new Watched(p, Files.getLastModifiedTime(p).toMillis(), Files.size(p)));
                }
            }
        }
        for (String extra : new String[]{"app/src/main/AndroidManifest.xml", ConfigLoader.FILE}) {
            Path p = root.resolve(extra);
            if (Files.exists(p)) {
                map.put(p, new Watched(p, Files.getLastModifiedTime(p).toMillis(), Files.size(p)));
            }
        }
        return map;
    }

    private TreeSet<String> diff(Map<Path, Watched> before, Map<Path, Watched> after) {
        TreeSet<String> changed = new TreeSet<>();
        var keys = new TreeSet<Path>();
        keys.addAll(before.keySet());
        keys.addAll(after.keySet());
        for (Path key : keys) {
            Watched a = before.get(key), b = after.get(key);
            if (a == null || b == null || a.mtime() != b.mtime() || a.size() != b.size()) {
                changed.add(key.getFileName().toString());
            }
        }
        return changed;
    }

    /** force-stop via adb shell (best-effort, sin romper el bucle si falla). */
    private static final class ProcessRunnerQuiet {
        static void forceStop(Adb adbUnused, String serial, String pkg) {
            try {
                String adbPath = SdkLocator.adb().map(Path::toString).orElse("adb");
                colibriui.cli.process.ProcessRunner.run(Path.of("."),
                    java.util.List.of(adbPath, "-s", serial, "shell", "am", "force-stop", pkg));
            } catch (Exception ignored) { }
        }
    }
}
