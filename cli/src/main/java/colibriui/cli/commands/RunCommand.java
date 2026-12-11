package colibriui.cli.commands;

import java.nio.file.Path;
import java.util.concurrent.Callable;

import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import colibriui.cli.android.Adb;
import colibriui.cli.android.SdkLocator;
import colibriui.cli.build.AndroidBuildPipeline;
import colibriui.cli.config.ConfigLoader;
import colibriui.cli.ui.Console;

/** `colibri run` — compila, instala (adb install -r), lanza y streamea logs. */
@Command(name = "run", description = "Compila, instala y lanza la app en un dispositivo.", mixinStandardHelpOptions = true)
public final class RunCommand implements Callable<Integer> {

    @Option(names = {"-d", "--device"}, description = "Serial del dispositivo (por defecto: primero online).")
    String deviceSerial;

    @Option(names = {"--release"}, description = "Compila en release en lugar de debug.")
    boolean release;

    @Option(names = {"--no-launch"}, description = "Instala pero no lanza la app ni streamea logs.")
    boolean noLaunch;

    @Override
    public Integer call() throws Exception {
        Path root = ConfigLoader.findProjectRoot(Path.of("."));
        var cfg = ConfigLoader.load(root);

        String adbPath = SdkLocator.adb(root)
            .orElseThrow(() -> new IllegalStateException(
                "No se encontro adb. Configura ANDROID_HOME o instala el Android SDK."))
            .toString();
        Adb adb = new Adb(adbPath);

        // 1) Dispositivo
        Console.step("Buscando dispositivos...");
        var devices = adb.devices().stream().filter(Adb.Device::isOnline).toList();
        if (devices.isEmpty()) {
            Console.error("No hay dispositivos conectados.");
            Console.dim("Inicia un emulador o conecta un telefono con depuracion USB activa.");
            Console.dim("Puedes listar dispositivos con `colibri devices`.");
            return 1;
        }
        Adb.Device target = deviceSerial != null
            ? devices.stream().filter(d -> d.serial().equals(deviceSerial)).findFirst()
                .orElseThrow(() -> new IllegalStateException("Dispositivo no encontrado: " + deviceSerial))
            : devices.get(0);
        Console.success("Dispositivo: " + target.serial() + " (" + target.model() + ")");

        // 2) Build (pipeline directo)
        Console.step("Compilando (" + (release ? "release" : "debug") + ")...");
        var result = AndroidBuildPipeline.build(root, cfg, release);
        Console.success("Compilacion OK");

        // 3) Instalar
        Console.step("Instalando...");
        if (!adb.install(target.serial(), result.apk())) {
            Console.error("Fallo la instalacion (adb install -r).");
            return 1;
        }
        Console.success("Instalado");

        if (noLaunch) return 0;

        // 4) Lanzar
        Console.step("Lanzando app...");
        if (!adb.launch(target.serial(), cfg.android().applicationId())) {
            Console.warn("No se pudo lanzar automaticamente; abre la app manualmente.");
        } else {
            Console.success("App lanzada");
        }

        // 5) Logs en vivo
        Console.info("");
        Console.dim("Streaming logs (Ctrl+C para salir):");
        return adb.logcat(target.serial(), null);
    }
}
