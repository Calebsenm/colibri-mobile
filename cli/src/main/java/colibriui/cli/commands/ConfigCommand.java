package colibriui.cli.commands;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.Callable;

import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import colibriui.cli.config.ConfigLoader;
import colibriui.cli.ui.Console;

/** `colibri config [--edit]` — muestra (o edita) colibri.yaml. */
@Command(name = "config", description = "Muestra la configuracion del proyecto.", mixinStandardHelpOptions = true)
public final class ConfigCommand implements Callable<Integer> {

    @Option(names = "--edit", description = "Abrir colibri.yaml en $EDITOR (o notepad en Windows).")
    boolean edit;

    @Override
    public Integer call() throws Exception {
        Path root = ConfigLoader.findProjectRoot(Path.of("."));
        Path yaml = root.resolve(ConfigLoader.FILE);
        if (edit) {
            String editor = System.getenv().getOrDefault("EDITOR",
                System.getProperty("os.name", "").toLowerCase().contains("win") ? "notepad" : "nano");
            int code = new ProcessBuilder(editor, yaml.toString()).inheritIO().start().waitFor();
            return code;
        }
        Console.info(Files.readString(yaml));
        return 0;
    }
}
