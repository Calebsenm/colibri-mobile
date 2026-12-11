package colibriui.cli;

import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.IVersionProvider;

import colibriui.cli.commands.AddCommand;
import colibriui.cli.commands.BuildCommand;
import colibriui.cli.commands.CleanCommand;
import colibriui.cli.commands.ConfigCommand;
import colibriui.cli.commands.CreateCommand;
import colibriui.cli.commands.DevCommand;
import colibriui.cli.commands.DevicesCommand;
import colibriui.cli.commands.DoctorCommand;
import colibriui.cli.commands.InitCommand;
import colibriui.cli.commands.LogsCommand;
import colibriui.cli.commands.RunCommand;
import colibriui.cli.commands.ScreenshotCommand;
import colibriui.cli.ui.Console;

/** Punto de entrada de la CLI de colibriUI (`colibri`). */
@Command(
    name = "colibri",
    mixinStandardHelpOptions = true,
    versionProvider = Main.VersionProvider.class,
    description = "Framework declarativo en Java para apps Android.",
    subcommands = {
        CreateCommand.class,
        InitCommand.class,
        DevCommand.class,
        ScreenshotCommand.class,
        RunCommand.class,
        BuildCommand.class,
        DevicesCommand.class,
        LogsCommand.class,
        DoctorCommand.class,
        CleanCommand.class,
        AddCommand.class,
        ConfigCommand.class
    }
)
public final class Main implements Runnable {

    @Override
    public void run() {
        CommandLine.usage(this, System.out);
    }

    public static void main(String[] args) {
        int exit = new CommandLine(new Main())
            .setExecutionExceptionHandler((ex, cmd, parseResult) -> {
                Console.error(ex.getMessage() != null ? ex.getMessage() : ex.toString());
                return 1;
            })
            .execute(args);
        System.exit(exit);
    }

    static final class VersionProvider implements IVersionProvider {
        @Override
        public String[] getVersion() {
            return new String[]{"colibriUI " + BuildInfo.VERSION + " (Java 21+)"};
        }
    }
}
