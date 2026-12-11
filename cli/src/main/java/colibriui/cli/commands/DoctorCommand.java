package colibriui.cli.commands;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

import picocli.CommandLine.Command;

import colibriui.cli.android.Adb;
import colibriui.cli.android.SdkLocator;
import colibriui.cli.build.FrameworkJars;
import colibriui.cli.config.ConfigLoader;
import colibriui.cli.ui.Console;

/** `colibri doctor` — diagnostico completo del entorno de desarrollo. */
@Command(name = "doctor", description = "Verifica el entorno de desarrollo.", mixinStandardHelpOptions = true)
public final class DoctorCommand implements Callable<Integer> {

    @Override
    public Integer call() {
        Console.header("colibri doctor");
        List<String> errors = new ArrayList<>();

        // --- Java ---
        String javaVer = System.getProperty("java.version", "?");
        int major;
        try { major = Integer.parseInt(javaVer.split("[.]")[0]); } catch (Exception e) { major = 0; }
        if (major >= 21) Console.success("Java " + javaVer + " (se requiere 21+)");
        else { Console.error("Java " + javaVer + " (se requiere 21+)"); errors.add("java"); }

        // --- Android SDK ---
        var sdk = SdkLocator.androidHome();
        if (sdk.isPresent()) Console.success("Android SDK: " + sdk.get());
        else { Console.error("Android SDK no encontrado (ANDROID_HOME no configurado y sin ruta por defecto)"); errors.add("sdk"); }

        // --- adb ---
        var adb = SdkLocator.adb();
        if (adb.isPresent()) Console.success("adb: " + adb.get());
        else { Console.error("adb no encontrado"); errors.add("adb"); }

        // --- build-tools (pipeline directo) ---
        if (sdk.isPresent()) {
            var bt = SdkLocator.latestBuildTools(sdk.get());
            if (bt.isEmpty()) {
                Console.error("build-tools no encontrado en el SDK");
                errors.add("build-tools");
            } else {
                Path dir = bt.get();
                boolean ok = true;
                for (String tool : List.of("aapt2", "zipalign")) {
                    Path p = dir.resolve(SdkLocator.exe(tool));
                    if (!Files.exists(p)) { Console.error(tool + " no encontrado en " + p); ok = false; }
                }
                for (String jar : List.of("lib/d8.jar", "lib/apksigner.jar")) {
                    if (!Files.exists(dir.resolve(jar))) { Console.error(jar + " no encontrado en build-tools"); ok = false; }
                }
                if (ok) Console.success("build-tools: " + dir + " (aapt2, d8, zipalign, apksigner)");
                else errors.add("build-tools");
            }
        }

        // --- plataforma android.jar ---
        if (sdk.isPresent() && SdkLocator.platformJar(sdk.get(), 36).isEmpty()) {
            Console.warn("No se encontro ninguna plataforma android.jar en el SDK");
        } else if (sdk.isPresent()) {
            Console.success("android.jar: " + SdkLocator.platformJar(sdk.get(), 36).get());
        }

        // --- jars del framework ---
        boolean inProject = false;
        try {
            Path root = ConfigLoader.findProjectRoot(Path.of("."));
            inProject = !FrameworkJars.findForProject(root).isEmpty()
                && Files.isDirectory(root.resolve("libs"));
            if (inProject) Console.success("Jars del framework en <proyecto>/libs/");
        } catch (IllegalStateException e) {
            Console.dim("(no estas en un proyecto colibriUI; se omite el chequeo de libs/)");
        }
        if (!inProject) {
            if (FrameworkJars.availableInLocalMaven()) {
                Console.success("Jars del framework en ~/.m2 (colibriui 0.1.0)");
            } else {
                Console.warn("Jars del framework no encontrados. Ejecuta `mvn install` en el repo del framework una vez.");
            }
        }

        // --- dispositivos ---
        if (adb.isPresent()) {
            long online = new Adb(adb.get().toString()).devices().stream().filter(Adb.Device::isOnline).count();
            if (online > 0) Console.success(online + " dispositivo(s) online");
            else Console.warn("Sin dispositivos conectados (inicia un emulador o conecta un telefono)");
        }

        Console.info("");
        if (!errors.isEmpty()) {
            Console.error("Errores: " + errors.size() + " (" + String.join(", ", errors) + ")");
            return 1;
        }
        Console.success("Todo listo.");
        return 0;
    }
}
