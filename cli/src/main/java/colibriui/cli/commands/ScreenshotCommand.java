package colibriui.cli.commands;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import colibriui.cli.android.Adb;
import colibriui.cli.android.SdkLocator;
import colibriui.cli.ui.Console;

/** `colibri screenshot [-o salida.png] [-d serial]` — captura la pantalla del dispositivo. */
@Command(name = "screenshot", description = "Captura la pantalla del dispositivo (PNG).", mixinStandardHelpOptions = true)
public final class ScreenshotCommand implements Callable<Integer> {

    @Option(names = {"-d", "--device"}, description = "Serial del dispositivo (por defecto: primero online).")
    String deviceSerial;

    @Option(names = {"-o", "--output"}, defaultValue = "screenshot.png", description = "Ruta del PNG de salida.")
    String output;

    @Override
    public Integer call() throws Exception {
        String adbPath = SdkLocator.adb()
            .orElseThrow(() -> new IllegalStateException("No se encontro adb (configura ANDROID_HOME)."))
            .toString();
        Adb adb = new Adb(adbPath);
        var online = adb.devices().stream().filter(Adb.Device::isOnline).toList();
        if (online.isEmpty()) {
            Console.error("No hay dispositivos conectados.");
            return 1;
        }
        Adb.Device target = deviceSerial != null
            ? online.stream().filter(d -> d.serial().equals(deviceSerial)).findFirst()
                .orElseThrow(() -> new IllegalStateException("Dispositivo no encontrado: " + deviceSerial))
            : online.get(0);

        List<String> cmd = new ArrayList<>(List.of(adbPath, "-s", target.serial(), "exec-out", "screencap", "-p"));
        Path out = Path.of(output).toAbsolutePath();
        ProcessBuilder pb = new ProcessBuilder(cmd).redirectErrorStream(false);
        Process p = pb.start();
        try (InputStream in = p.getInputStream()) {
            Files.copy(in, out, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
        int code = p.waitFor();
        if (code != 0) {
            Console.error("screencap fallo (exit " + code + ").");
            return code;
        }
        Console.success("Captura guardada: " + out + " (" + target.serial() + ")");
        return 0;
    }
}
