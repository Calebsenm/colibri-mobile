package colibriui.cli.commands;

import java.nio.file.Path;
import java.util.concurrent.Callable;

import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import colibriui.cli.build.AndroidBuildPipeline;
import colibriui.cli.config.ConfigLoader;
import colibriui.cli.ui.Console;

/** `colibri build [--release]` — compila el APK con el pipeline directo (sin Gradle). */
@Command(name = "build", description = "Compila la app (APK) con el pipeline directo.", mixinStandardHelpOptions = true)
public final class BuildCommand implements Callable<Integer> {

    @Option(names = {"--release"}, description = "Build de release (mismo pipeline; firma debug en el MVP).")
    boolean release;

    @Override
    public Integer call() throws Exception {
        Path root = ConfigLoader.findProjectRoot(Path.of("."));
        var cfg = ConfigLoader.load(root);

        Console.header("Build: " + (release ? "release" : "debug"));
        var result = AndroidBuildPipeline.build(root, cfg, release);
        Console.success("Build completado");
        Console.dim("Salida: " + result.apk().toAbsolutePath());
        return 0;
    }
}
