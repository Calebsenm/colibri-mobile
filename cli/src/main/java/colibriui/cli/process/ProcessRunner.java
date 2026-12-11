package colibriui.cli.process;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;

/** Ejecutor central de procesos externos (aapt2, d8, adb...). Todos los comandos pasan por aqui. */
public final class ProcessRunner {

    /** Resultado capturado. stdout y stderr van mezclados en {@code stdout} (evita interbloqueos). */
    public record Result(int exitCode, String stdout, String stderr) {
        public boolean ok() { return exitCode == 0; }
    }

    /** Ejecuta y captura la salida combinada. */
    public static Result run(Path workDir, List<String> command) {
        try {
            ProcessBuilder pb = new ProcessBuilder(command)
                .directory(workDir.toFile())
                .redirectErrorStream(true);
            Process p = pb.start();
            String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            int code = p.waitFor();
            return new Result(code, out, "");
        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) Thread.currentThread().interrupt();
            throw new RuntimeException("Fallo ejecutando " + String.join(" ", command) + ": " + e.getMessage(), e);
        }
    }

    /** Ejecuta heredando stdout/stderr (logs en vivo, herramientas verbosas). */
    public static int runInteractive(Path workDir, List<String> command) {
        try {
            ProcessBuilder pb = new ProcessBuilder(command)
                .directory(workDir.toFile())
                .inheritIO();
            return pb.start().waitFor();
        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) Thread.currentThread().interrupt();
            throw new RuntimeException("Fallo ejecutando " + String.join(" ", command) + ": " + e.getMessage(), e);
        }
    }
}
