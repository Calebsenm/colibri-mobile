package colibriui.cli.commands;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;

import colibriui.cli.config.ColibriConfig;
import colibriui.cli.config.ConfigLoader;
import colibriui.cli.ui.Console;

/** `colibri add group:artifact@version` — anade una dependencia a colibri.yaml. */
@Command(name = "add", description = "Añade una dependencia del framework a colibri.yaml.", mixinStandardHelpOptions = true)
public final class AddCommand implements Callable<Integer> {

    @Parameters(index = "0", description = "Coordenada: group:artifact@version")
    String coordinate;

    @Override
    public Integer call() {
        Path root = ConfigLoader.findProjectRoot(Path.of("."));
        ColibriConfig cfg = ConfigLoader.load(root);
        List<String> deps = new ArrayList<>(cfg.dependencies());
        if (deps.contains(coordinate)) {
            Console.warn("Ya existe: " + coordinate);
            return 0;
        }
        deps.add(coordinate);
        ConfigLoader.save(root, new ColibriConfig(
            cfg.name(), cfg.version(), cfg.org(),
            cfg.android(), cfg.theme(), deps, cfg.build()));
        Console.success("Añadido: " + coordinate);
        Console.dim("Nota: las dependencias externas aun no se resuelven en el pipeline directo (MVP).");
        Console.dim("Ejecuta `colibri run` para recompilar.");
        return 0;
    }
}
