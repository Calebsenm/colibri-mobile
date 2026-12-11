package colibriui.android;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import colibriui.theme.Colors;

/**
 * Feedback imperativo (no se declara en el arbol): se llama desde logica/callbacks.
 *
 * <pre>{@code
 * Feedback.toast(this, "Copiado al portapapeles");
 * Feedback.snackbar(this, "Guardado correctamente");
 * Feedback.alert(this, "¿Eliminar cuenta?", "Esta accion no se puede deshacer.", this::deleteAccount);
 * }</pre>
 *
 * <p>Snackbar es un overlay propio (sin Material): barra inferior que se
 * retira sola a los 3s. Alert usa AlertDialog del framework.
 */
public final class Feedback {
    private Feedback() {}

    private static final int SNACKBAR_TAG = 0xC01B12;

    /** Toast nativo de Android (mensaje breve). */
    public static void toast(Activity activity, CharSequence message) {
        Toast.makeText(activity, message, Toast.LENGTH_SHORT).show();
    }

    /** Barra inferior efimera (3s) sobre la ventana actual. */
    public static void snackbar(Activity activity, CharSequence message) {
        snackbar(activity, message, Colors.GRAY_DARK.toArgb());
    }

    /** Snackbar de exito: verde con ✓. */
    public static void snackbarSuccess(Activity activity, CharSequence message) {
        snackbar(activity, "✓  " + message, Colors.GREEN.toArgb());
    }

    /** Snackbar de error: rojo con !. */
    public static void snackbarError(Activity activity, CharSequence message) {
        snackbar(activity, "✗  " + message, Colors.RED.toArgb());
    }

    /** Snackbar informativo: azul oscuro con i. */
    public static void snackbarInfo(Activity activity, CharSequence message) {
        snackbar(activity, "i  " + message, Colors.INDIGO_DARK.toArgb());
    }

    private static void snackbar(Activity activity, CharSequence message, int bgColor) {
        ViewGroup decor = (ViewGroup) activity.getWindow().getDecorView();
        // Retirar una anterior si existe.
        decor.findViewWithTag(SNACKBAR_TAG);
        for (int i = decor.getChildCount() - 1; i >= 0; i--) {
            View child = decor.getChildAt(i);
            if (child.getTag() != null && child.getTag().equals(SNACKBAR_TAG)) decor.removeView(child);
        }
        TextView bar = new TextView(activity);
        bar.setTag(SNACKBAR_TAG);
        bar.setText(message);
        bar.setTextColor(android.graphics.Color.WHITE);
        android.graphics.drawable.GradientDrawable barBg = new android.graphics.drawable.GradientDrawable();
        barBg.setShape(android.graphics.drawable.GradientDrawable.RECTANGLE);
        barBg.setCornerRadius(12 * activity.getResources().getDisplayMetrics().density);
        barBg.setColor(bgColor);
        bar.setBackground(barBg);
        bar.setElevation(12 * activity.getResources().getDisplayMetrics().density / 2);
        int pad = (int) (12 * activity.getResources().getDisplayMetrics().density);
        bar.setPadding(pad, pad, pad, pad);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        lp.setMargins(pad, 0, pad, pad);
        decor.addView(bar, lp);
        new Handler(Looper.getMainLooper()).postDelayed(() -> decor.removeView(bar), 3000);
    }

    /** Dialogo modal de confirmacion: Aceptar ejecuta la accion, Cancelar solo cierra. */
    public static void alert(Activity activity, String title, String message, Runnable onConfirm) {
        new AlertDialog.Builder(activity)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("Aceptar", (d, w) -> { if (onConfirm != null) onConfirm.run(); })
            .setNegativeButton("Cancelar", null)
            .show();
    }

    /** Dialogo modal informativo (un solo boton). */
    public static void info(Activity activity, String title, String message) {
        new AlertDialog.Builder(activity)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("Aceptar", null)
            .show();
    }

    /** Atajo de confirmacion: Aceptar en rojo (Danger), Cancelar neutro. */
    public static void confirm(Activity activity, String title, String message,
                               Runnable onConfirm, Runnable onCancel) {
        AlertDialog dialog = new AlertDialog.Builder(activity)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("Aceptar", (d, w) -> { if (onConfirm != null) onConfirm.run(); })
            .setNegativeButton("Cancelar", (d, w) -> { if (onCancel != null) onCancel.run(); })
            .create();
        dialog.setOnShowListener(d -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setTextColor(Colors.RED.toArgb());
        });
        dialog.show();
    }

    /** BottomSheet/Dialog declarativos aun no implementados: ver docs/widgets.md (seccion Feedback). */
}
