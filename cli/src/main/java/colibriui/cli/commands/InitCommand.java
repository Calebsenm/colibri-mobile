package colibriui.cli.commands;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.Callable;

import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import colibriui.cli.build.FrameworkJars;
import colibriui.cli.config.ColibriConfig;
import colibriui.cli.config.ConfigLoader;
import colibriui.cli.template.ProjectScaffolder;
import colibriui.cli.ui.Console;

/** `colibri init` — convierte el directorio actual en un proyecto colibriUI. */
@Command(name = "init", description = "Inicializa un proyecto colibriUI en el directorio actual.", mixinStandardHelpOptions = true)
public final class InitCommand implements Callable<Integer> {

    @Option(names = {"--org"}, defaultValue = "com.example", description = "Package de la organizacion.")
    String org;

    @Option(names = {"--template"}, defaultValue = "counter", description = "Plantilla inicial: counter | blank | list")
    String template;

    @Override
    public Integer call() throws Exception {
        Path root = Path.of(".").toAbsolutePath().normalize();
        if (Files.exists(root.resolve(ConfigLoader.FILE))) {
            Console.warn("Este directorio ya es un proyecto colibriUI (" + ConfigLoader.FILE + " existe).");
            return 0;
        }
        String name = ProjectScaffolder.sanitize(root.getFileName().toString());
        String applicationId = org + "." + name;
        ColibriConfig cfg = ColibriConfig.defaults(name, org, applicationId, applicationId + ".AppTheme", 24);

        Console.header("Inicializando proyecto colibriUI: " + name);
        ProjectScaffolder.scaffold(root, cfg, template);
        var jars = FrameworkJars.findInLocalMaven()
            .orElseGet(() -> FrameworkJars.findInColibriHome().orElse(List.of()));
        ProjectScaffolder.copyFrameworkJars(root, jars);
        ConfigLoader.save(root, cfg);
        Console.success("Proyecto inicializado.");
        Console.nextSteps("colibri run");
        return 0;
    }
}
