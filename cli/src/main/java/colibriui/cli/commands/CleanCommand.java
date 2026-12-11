package colibriui.cli.commands;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.concurrent.Callable;

import picocli.CommandLine.Command;

import colibriui.cli.config.ConfigLoader;
import colibriui.cli.ui.Console;

/** `colibri clean` — borra artefactos de build del pipeline directo. */
@Command(name = "clean", description = "Limpia artefactos de build.", mixinStandardHelpOptions = true)
public final class CleanCommand implements Callable<Integer> {
    @Override
    public Integer call() throws Exception {
        Path root = ConfigLoader.findProjectRoot(Path.of("."));
        Console.step("Limpiando...");
        deleteRecursively(root.resolve("build"));
        deleteRecursively(root.resolve("app/build"));
        Console.success("Limpio");
        return 0;
    }

    private static void deleteRecursively(Path dir) throws IOException {
        if (!Files.exists(dir)) return;
        try (var walk = Files.walk(dir)) {
            walk.sorted(Comparator.reverseOrder()).forEach(p -> {
                try { Files.deleteIfExists(p); } catch (IOException ignored) { }
            });
        }
    }
}
