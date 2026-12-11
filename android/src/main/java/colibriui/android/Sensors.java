package colibriui.android;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;

import colibriui.core.State;

/** Sensores del dispositivo como State reactivos (brujula = azimuth suavizado). */
public final class Sensors {
    private Sensors() {}

    /** Handle para desregistrar el listener al terminar (close()). */
    public static final class HeadingHandle implements AutoCloseable {
        private final SensorManager manager;
        private final SensorEventListener listener;
        private boolean closed;

        HeadingHandle(SensorManager manager, SensorEventListener listener) {
            this.manager = manager;
            this.listener = listener;
        }

        @Override
        public void close() {
            if (closed) return;
            closed = true;
            manager.unregisterListener(listener);
        }
    }

    /**
     * Rumbo magnetico (0=Norte, 90=Este…) suavizado, publicado en el State.
     * Devuelve un handle para cerrar() cuando la pantalla desaparezca.
     */
    public static HeadingHandle startHeading(Context ctx, State<Double> headingOut) {
        SensorManager mgr = (SensorManager) ctx.getSystemService(Context.SENSOR_SERVICE);
        float[] gravity = new float[3];
        float[] magnetic = new float[3];
        boolean[] ready = {false, false};
        double[] current = {headingOut.get() == null ? 0 : headingOut.get()};

        SensorEventListener listener = new SensorEventListener() {
            @Override public void onSensorChanged(SensorEvent event) {
                if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
                    System.arraycopy(event.values, 0, gravity, 0, 3);
                    ready[0] = true;
                } else if (event.sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD) {
                    System.arraycopy(event.values, 0, magnetic, 0, 3);
                    ready[1] = true;
                }
                if (!ready[0] || !ready[1]) return;
                float[] rotation = new float[9];
                if (!SensorManager.getRotationMatrix(rotation, null, gravity, magnetic)) return;
                float[] orientation = new float[3];
                SensorManager.getOrientation(rotation, orientation);
                double azimuth = Math.toDegrees(orientation[0]);
                if (azimuth < 0) azimuth += 360;
                // Suavizado angular (interpolacion por el camino corto).
                double diff = azimuth - current[0];
                while (diff > 180) diff -= 360;
                while (diff < -180) diff += 360;
                current[0] += diff * 0.18;
                double normalized = current[0] % 360;
                if (normalized < 0) normalized += 360;
                if (headingOut.get() == null || Math.abs(normalized - headingOut.get()) > 0.7) {
                    headingOut.set(normalized);
                }
            }

            @Override public void onAccuracyChanged(Sensor sensor, int accuracy) { }
        };

        Sensor accel = mgr.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        Sensor mag = mgr.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);
        if (accel != null) mgr.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI);
        if (mag != null) mgr.registerListener(listener, mag, SensorManager.SENSOR_DELAY_UI);
        return new HeadingHandle(mgr, listener);
    }
}
