package colibriui.cli.android;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import colibriui.cli.process.ProcessRunner;

/** Wrapper de adb: devices, install, launch, logcat. */
public final class Adb {
    private final String adbPath;

    public Adb(String adbPath) { this.adbPath = adbPath; }

    public record Device(String serial, String state, String model) {
        public boolean isOnline() { return "device".equals(state); }
    }

    /** {@code adb devices -l} parseado. */
    public List<Device> devices() {
        var r = ProcessRunner.run(Path.of("."), List.of(adbPath, "devices", "-l"));
        List<Device> out = new ArrayList<>();
        r.stdout().lines().skip(1).filter(l -> !l.isBlank()).forEach(l -> {
            String[] parts = l.trim().split("\\s+");
            String serial = parts[0];
            String state = parts.length > 1 ? parts[1] : "unknown";
            String model = "?";
            for (String p : parts) if (p.startsWith("model:")) model = p.substring(6);
            out.add(new Device(serial, state, model));
        });
        return out;
    }

    /** {@code adb install -r <apk>}. adb devuelve 0 incluso con fallos: se mira la salida. */
    public boolean install(String serial, Path apk) {
        List<String> cmd = serialCmd(serial, "install", "-r", apk.toString());
        var r = ProcessRunner.run(Path.of("."), cmd);
        return r.stdout().contains("Success") || (r.ok() && !r.stdout().contains("Failure"));
    }

    /** {@code adb shell am start -n <package>/.MainActivity}. */
    public boolean launch(String serial, String pkg) {
        List<String> cmd = serialCmd(serial, "shell", "am", "start", "-n", pkg + "/.MainActivity");
        return ProcessRunner.run(Path.of("."), cmd).ok();
    }

    /** {@code adb logcat} en vivo (bloquea hasta Ctrl+C). */
    public int logcat(String serial, String filter) {
        List<String> cmd = new ArrayList<>(serialPrefix(serial));
        cmd.addAll(List.of("logcat", "-v", "color"));
        if (filter != null && !filter.isBlank()) cmd.addAll(List.of("-s", filter));
        return ProcessRunner.runInteractive(Path.of("."), cmd);
    }

    private List<String> serialPrefix(String serial) {
        return serial != null ? List.of(adbPath, "-s", serial) : List.of(adbPath);
    }

    private List<String> serialCmd(String serial, String... rest) {
        List<String> cmd = new ArrayList<>(serialPrefix(serial));
        cmd.addAll(List.of(rest));
        return cmd;
    }
}
