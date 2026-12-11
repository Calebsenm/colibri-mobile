package colibriui.android;

import android.app.Activity;
import android.content.Context;
import android.hardware.biometrics.BiometricManager;
import android.hardware.biometrics.BiometricPrompt;
import android.os.Build;
import android.os.CancellationSignal;

/**
 * Autenticacion biometrica real del sistema (huella/rostro) via
 * {@link BiometricPrompt}. Sin dependencias de Google Play.
 */
public final class Biometrics {
    private Biometrics() {}

    public interface Callback {
        void onSuccess();
        void onError(String message);
    }

    /** true si el dispositivo tiene biometria utilizable y enrolada. */
    public static boolean isAvailable(Context ctx) {
        try {
            if (Build.VERSION.SDK_INT >= 30) {
                BiometricManager mgr = ctx.getSystemService(BiometricManager.class);
                return mgr != null
                    && mgr.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK)
                        == BiometricManager.BIOMETRIC_SUCCESS;
            }
            if (Build.VERSION.SDK_INT == 29) {
                BiometricManager mgr = ctx.getSystemService(BiometricManager.class);
                @SuppressWarnings("deprecation")
                int result = mgr != null ? mgr.canAuthenticate() : BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE;
                return result == BiometricManager.BIOMETRIC_SUCCESS;
            }
        } catch (Exception ignored) { }
        return false;
    }

    /** Muestra el prompt del sistema; el boton negativo permite salir con PIN (error cancelado). */
    public static void prompt(Activity activity, String title, String subtitle, Callback callback) {
        if (Build.VERSION.SDK_INT < 28) {
            callback.onError("Biometría no disponible en este dispositivo");
            return;
        }
        BiometricPrompt prompt = new BiometricPrompt.Builder(activity)
            .setTitle(title)
            .setSubtitle(subtitle)
            .setNegativeButton("Usar PIN", activity.getMainExecutor(),
                (dialog, which) -> callback.onError("Autenticación cancelada"))
            .build();
        prompt.authenticate(new CancellationSignal(), activity.getMainExecutor(),
            new BiometricPrompt.AuthenticationCallback() {
                @Override public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                    callback.onSuccess();
                }
                @Override public void onAuthenticationError(int errorCode, CharSequence errString) {
                    callback.onError(errString.toString());
                }
            });
    }
}
