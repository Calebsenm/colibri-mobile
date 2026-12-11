package colibriui.cli.commands;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.Callable;

import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import colibriui.cli.build.FrameworkJars;
import colibriui.cli.config.ColibriConfig;
import colibriui.cli.config.ConfigLoader;
import colibriui.cli.template.ProjectScaffolder;
import colibriui.cli.ui.Console;

/** `colibri create <nombre>` — genera un proyecto nuevo listo para compilar. */
@Command(name = "create", description = "Crea un nuevo proyecto colibriUI.", mixinStandardHelpOptions = true)
public final class CreateCommand implements Callable<Integer> {

    @Parameters(index = "0", description = "Nombre del proyecto (p. ej. mi_app).")
    String name;

    @Option(names = {"--org"}, defaultValue = "com.example", description = "Package de la organizacion.")
    String org;

    @Option(names = {"--min-sdk"}, defaultValue = "24", description = "minSdk de Android.")
    int minSdk;

    @Option(names = {"--template"}, defaultValue = "counter", description = "Plantilla inicial: counter | blank | list | calculator")
    String template;

    @Override
    public Integer call() throws Exception {
        if (!List.of("counter", "blank", "list", "calculator").contains(template)) {
            Console.error("Plantilla desconocida: " + template + " (usa counter | blank | list | calculator)");
            return 1;
        }
        Path projectRoot = Path.of(name);
        if (Files.exists(projectRoot)) {
            Console.error("La carpeta '" + name + "' ya existe.");
            return 1;
        }

        Console.header("Creando proyecto colibriUI: " + name);

        String pkgSegment = ProjectScaffolder.sanitize(name);
        String applicationId = org + "." + pkgSegment;
        ColibriConfig cfg = ColibriConfig.defaults(name, org, applicationId, applicationId + ".AppTheme", minSdk);

        Console.step("Generando estructura de directorios...");
        ProjectScaffolder.scaffold(projectRoot, cfg, template);
        Console.success("Estructura creada");

        Console.step("Copiando jars del framework a libs/...");
        var jars = FrameworkJars.findInLocalMaven()
            .orElseGet(() -> FrameworkJars.findInColibriHome().orElse(List.of()));
        int copied = ProjectScaffolder.copyFrameworkJars(projectRoot, jars);
        if (copied > 0) {
            Console.success(copied + " jars copiados a libs/");
        } else {
            Console.warn("No se copiaron jars del framework (buscalos en ~/.m2 tras `mvn install` en el repo del framework," +
                " o defines COLIBRI_HOME). El build los resolvera de ~/.m2 igualmente.");
        }

        Console.step("Escribiendo colibri.yaml...");
        ConfigLoader.save(projectRoot, cfg);
        Console.success("Configuracion guardada");

        Console.success("Proyecto '" + name + "' listo.");
        Console.nextSteps(
            "cd " + name,
            "colibri run",
            "",
            "Edita " + cfg.theme().entry().replace('.', '/') + ".java para personalizar el tema."
        );
        return 0;
    }
}
