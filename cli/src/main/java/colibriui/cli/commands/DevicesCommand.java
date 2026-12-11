package colibriui.cli.commands;

import java.util.concurrent.Callable;

import picocli.CommandLine.Command;

import colibriui.cli.android.Adb;
import colibriui.cli.android.SdkLocator;
import colibriui.cli.ui.Console;

/** `colibri devices` — lista dispositivos/emuladores conectados. */
@Command(name = "devices", description = "Lista dispositivos conectados.", mixinStandardHelpOptions = true)
public final class DevicesCommand implements Callable<Integer> {
    @Override
    public Integer call() {
        String adb = SdkLocator.adb()
            .orElseThrow(() -> new IllegalStateException("No se encontro adb (configura ANDROID_HOME)."))
            .toString();
        var list = new Adb(adb).devices();
        if (list.isEmpty()) {
            Console.dim("Sin dispositivos.");
            return 0;
        }
        for (var d : list) {
            String mark = d.isOnline() ? "✓" : "✗";
            Console.info(mark + " " + d.serial() + "  " + d.model() + "  [" + d.state() + "]");
        }
        return 0;
    }
}
