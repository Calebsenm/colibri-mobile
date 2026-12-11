package colibriui.cli.commands;

import java.util.concurrent.Callable;

import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import colibriui.cli.android.Adb;
import colibriui.cli.android.SdkLocator;

/** `colibri logs [-d serial] [-f TAG]` — stream de logcat. */
@Command(name = "logs", description = "Stream de logcat.", mixinStandardHelpOptions = true)
public final class LogsCommand implements Callable<Integer> {

    @Option(names = {"-d", "--device"}, description = "Serial del dispositivo.")
    String device;

    @Option(names = {"-f", "--filter"}, description = "Tag a filtrar (-s).")
    String filter;

    @Override
    public Integer call() {
        String adb = SdkLocator.adb()
            .orElseThrow(() -> new IllegalStateException("No se encontro adb (configura ANDROID_HOME)."))
            .toString();
        return new Adb(adb).logcat(device, filter);
    }
}
