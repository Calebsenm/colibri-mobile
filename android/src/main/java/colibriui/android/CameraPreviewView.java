package colibriui.android;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.ImageFormat;
import android.graphics.Matrix;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.SurfaceTexture;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraCaptureSession;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraDevice;
import android.hardware.camera2.CameraManager;
import android.hardware.camera2.CaptureResult;
import android.hardware.camera2.CaptureRequest;
import android.hardware.camera2.params.StreamConfigurationMap;
import android.media.Image;
import android.media.ImageReader;
import android.os.Handler;
import android.os.HandlerThread;
import android.util.Size;
import android.view.Surface;
import android.view.TextureView;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import colibriui.core.State;

/**
 * Preview de camara con Camera2 controlado declarativamente por State:
 * front (frontal/trasera), flash (antorcha), captureSignal (incrementar
 * dispara la foto) y photoPath (ruta del JPEG resultante).
 * Pide el permiso CAMERA al aparecer si no lo tiene.
 */
final class CameraPreviewView extends TextureView implements TextureView.SurfaceTextureListener {
    private final State<Boolean> front;
    private final State<Boolean> flash;
    private final State<Integer> captureSignal;
    private final State<String> photoPath;
    private final boolean faceDetect;
    private FaceOverlayView overlay;
    private volatile List<Rect> faces = List.of();
    private Rect activeArray;
    private CameraCharacteristics characteristics;
    private boolean frontCurrent;
    private int sensorOrientation;
    private float textureRotationDeg;

    private final Object lock = new Object();
    private HandlerThread thread;
    private Handler handler;
    private CameraDevice device;
    private CameraCaptureSession session;
    private ImageReader reader;
    private String cameraId;
    private Size previewSize = new Size(1280, 960);
    private Size jpegSize = new Size(1280, 960);
    private int lastCaptureSignal;

    CameraPreviewView(Context ctx, State<Boolean> front, State<Boolean> flash,
                      State<Integer> captureSignal, State<String> photoPath, boolean faceDetect) {
        super(ctx);
        this.front = front;
        this.flash = flash;
        this.captureSignal = captureSignal;
        this.photoPath = photoPath;
        this.faceDetect = faceDetect;
        setSurfaceTextureListener(this);
        // OJO: TextureView NO admite background drawable (setBackgroundColor crashea).
        // El renderer lo envuelve en un FrameLayout negro.
        front.observe(() -> {
            synchronized (lock) { reopenLocked(); }
        });
        flash.observe(() -> applyTorch());
        captureSignal.observe(() -> {
            int signal = captureSignal.get() == null ? 0 : captureSignal.get();
            if (signal > lastCaptureSignal) {
                lastCaptureSignal = signal;
                takePicture();
            }
        });
        lastCaptureSignal = captureSignal.get() == null ? 0 : captureSignal.get();
    }

    private final CameraCaptureSession.CaptureCallback previewCallback =
        new CameraCaptureSession.CaptureCallback() {
            @Override
            public void onCaptureCompleted(CameraCaptureSession s, CaptureRequest req,
                                           android.hardware.camera2.TotalCaptureResult result) {
                if (!faceDetect) return;
                android.hardware.camera2.params.Face[] detected =
                    result.get(CaptureResult.STATISTICS_FACES);
                faces = detected == null ? List.of()
                    : Arrays.stream(detected).map(android.hardware.camera2.params.Face::getBounds).toList();
                FaceOverlayView ov = overlay;
                if (ov != null) ov.postInvalidateOnAnimation();
            }
        };

    void setOverlay(FaceOverlayView overlay) { this.overlay = overlay; }
    java.util.List<Rect> faces() { return faces; }
    Rect activeArray() { return activeArray; }
    boolean isFrontCurrent() { return frontCurrent; }
    int sensorOrientation() { return sensorOrientation; }
    float textureRotationDeg() { return textureRotationDeg; }

    /**
     * Transform del preview: rota el contenido segun (sensor - pantalla) y lo
     * escala uniforme para rellenar la vista recortando (sin deformar), con
     * setPolyToPoly entre las esquinas de la VISTA rotadas y el rect de llenado.
     */
    private void configureTransform(int viewWidth, int viewHeight) {
        if (!isAvailable() || previewSize == null || viewWidth == 0 || viewHeight == 0) return;
        android.view.Display display = ((android.view.WindowManager) getContext()
            .getSystemService(Context.WINDOW_SERVICE)).getDefaultDisplay();
        int displayDegrees = display.getRotation() * 90;
        float rotation = (sensorOrientation - displayDegrees + 360) % 360;
        textureRotationDeg = rotation;

        float cx = viewWidth / 2f, cy = viewHeight / 2f;
        double rad = Math.toRadians(rotation);
        double cos = Math.cos(rad), sin = Math.sin(rad);
        float[][] corners = {{0, 0}, {viewWidth, 0}, {viewWidth, viewHeight}, {0, viewHeight}};
        float[][] rotated = new float[4][2];
        float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE;
        float maxX = -Float.MAX_VALUE, maxY = -Float.MAX_VALUE;
        for (int i = 0; i < 4; i++) {
            float dx = corners[i][0] - cx, dy = corners[i][1] - cy;
            rotated[i][0] = (float) (cx + dx * cos - dy * sin);
            rotated[i][1] = (float) (cy + dx * sin + dy * cos);
            minX = Math.min(minX, rotated[i][0]); maxX = Math.max(maxX, rotated[i][0]);
            minY = Math.min(minY, rotated[i][1]); maxY = Math.max(maxY, rotated[i][1]);
        }
        float bw = maxX - minX, bh = maxY - minY;
        float scale = Math.max(viewWidth / bw, viewHeight / bh);
        float dw = bw * scale, dh = bh * scale;
        float dx0 = (viewWidth - dw) / 2f, dy0 = (viewHeight - dh) / 2f;
        float[] src = orderCorners(rotated);
        float[] dst = {dx0, dy0, dx0 + dw, dy0, dx0 + dw, dy0 + dh, dx0, dy0 + dh};
        Matrix matrix = new Matrix();
        if (!matrix.setPolyToPoly(src, 0, dst, 0, 4)) return;
        if (frontCurrent) {
            matrix.postScale(-1, 1, cx, cy);
        }
        setTransform(matrix);
    }

    /** Ordena 4 esquinas rotadas como TL, TR, BR, BL (por comparacion de coordenadas). */
    private static float[] orderCorners(float[][] pts) {
        float[] out = new float[8];
        int tl = 0, br = 0, tr = 0, bl = 0;
        for (int i = 1; i < 4; i++) {
            float sum = pts[i][0] + pts[i][1], diff = pts[i][0] - pts[i][1];
            if (sum < pts[tl][0] + pts[tl][1]) tl = i;
            if (sum > pts[br][0] + pts[br][1]) br = i;
            if (diff > pts[tr][0] - pts[tr][1]) tr = i;
            if (diff < pts[bl][0] - pts[bl][1]) bl = i;
        }
        int[] order = {tl, tr, br, bl};
        for (int i = 0; i < 4; i++) {
            out[i * 2] = pts[order[i]][0];
            out[i * 2 + 1] = pts[order[i]][1];
        }
        return out;
    }

    private void ensurePermission() {
        Context ctx = getContext();
        if (ctx.checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED
                && ctx instanceof Activity activity) {
            activity.requestPermissions(new String[]{Manifest.permission.CAMERA}, 4701);
        }
    }

    private CameraManager manager() {
        return (CameraManager) getContext().getSystemService(Context.CAMERA_SERVICE);
    }

    private void reopenLocked() {
        closeLocked();
        if (isAvailable()) openCameraLocked();
        applyTorch();
    }

    private void openCameraLocked() {
        ensurePermission();
        try {
            CameraManager mgr = manager();
            boolean wantFront = Boolean.TRUE.equals(front.get());
            String chosen = null;
            for (String id : mgr.getCameraIdList()) {
                CameraCharacteristics cc = mgr.getCameraCharacteristics(id);
                Integer facing = cc.get(CameraCharacteristics.LENS_FACING);
                boolean isFront = facing != null && facing == CameraCharacteristics.LENS_FACING_FRONT;
                if (isFront == wantFront) { chosen = id; break; }
            }
            if (chosen == null && mgr.getCameraIdList().length > 0) chosen = mgr.getCameraIdList()[0];
            if (chosen == null) return;
            cameraId = chosen;
            CameraCharacteristics cc = mgr.getCameraCharacteristics(chosen);
            characteristics = cc;
            frontCurrent = wantFront;
            activeArray = cc.get(CameraCharacteristics.SENSOR_INFO_ACTIVE_ARRAY_SIZE);
            Integer so = cc.get(CameraCharacteristics.SENSOR_ORIENTATION);
            sensorOrientation = so == null ? 0 : so;
            StreamConfigurationMap map = cc.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP);
            if (map != null) {
                previewSize = chooseSize(map.getOutputSizes(SurfaceTexture.class), 1920);
                jpegSize = chooseSize(map.getOutputSizes(ImageFormat.JPEG), 1920);
            }
            if (thread == null) {
                thread = new HandlerThread("colibri-camera");
                thread.start();
                handler = new Handler(thread.getLooper());
            }
            mgr.openCamera(chosen, new CameraDevice.StateCallback() {
                @Override public void onOpened(CameraDevice d) {
                    synchronized (lock) {
                        device = d;
                        createSessionLocked();
                    }
                }
                @Override public void onDisconnected(CameraDevice d) {
                    synchronized (lock) { closeLocked(); }
                }
                @Override public void onError(CameraDevice d, int error) {
                    synchronized (lock) { closeLocked(); }
                }
            }, handler);
        } catch (Exception ignored) { }
    }

    private Size chooseSize(Size[] sizes, int maxDim) {
        if (sizes == null || sizes.length == 0) return new Size(1280, 960);
        Size best = sizes[0];
        double bestDiff = Double.MAX_VALUE;
        for (Size s : sizes) {
            if (s.getWidth() > maxDim || s.getHeight() > maxDim) continue;
            double diff = Math.abs((double) s.getWidth() / s.getHeight() - 4.0 / 3.0);
            if (diff < bestDiff) { bestDiff = diff; best = s; }
        }
        return best;
    }

    private void createSessionLocked() {
        try {
            SurfaceTexture st = getSurfaceTexture();
            if (st == null || device == null) return;
            st.setDefaultBufferSize(previewSize.getWidth(), previewSize.getHeight());
            Surface previewSurface = new Surface(st);
            reader = ImageReader.newInstance(jpegSize.getWidth(), jpegSize.getHeight(), ImageFormat.JPEG, 1);
            reader.setOnImageAvailableListener(r -> {
                try (Image image = r.acquireLatestImage()) {
                    if (image == null) return;
                    ByteBuffer buffer = image.getPlanes()[0].getBuffer();
                    byte[] bytes = new byte[buffer.remaining()];
                    buffer.get(bytes);
                    File out = new File(getContext().getCacheDir(),
                        "pulse_" + System.currentTimeMillis() + ".jpg");
                    try (FileOutputStream fos = new FileOutputStream(out)) {
                        fos.write(bytes);
                    }
                    photoPath.set(out.getAbsolutePath());
                } catch (Exception ignored) { }
            }, handler);
            device.createCaptureSession(Arrays.asList(previewSurface, reader.getSurface()),
                new CameraCaptureSession.StateCallback() {
                    @Override public void onConfigured(CameraCaptureSession s) {
                        synchronized (lock) {
                            session = s;
                            startRepeatingLocked();
                        }
                    }
                    @Override public void onConfigureFailed(CameraCaptureSession s) { }
                }, handler);
        } catch (Exception ignored) { }
    }

    private void startRepeatingLocked() {
        if (device == null || session == null) return;
        try {
            CaptureRequest.Builder b = device.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW);
            b.addTarget(new Surface(getSurfaceTexture()));
            b.set(CaptureRequest.CONTROL_AF_MODE, CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_PICTURE);
            if (faceDetect && characteristics != null) {
                int[] modes = characteristics.get(
                    CameraCharacteristics.STATISTICS_INFO_AVAILABLE_FACE_DETECT_MODES);
                if (modes != null) {
                    for (int m : modes) {
                        if (m == CaptureRequest.STATISTICS_FACE_DETECT_MODE_SIMPLE) {
                            b.set(CaptureRequest.STATISTICS_FACE_DETECT_MODE,
                                CaptureRequest.STATISTICS_FACE_DETECT_MODE_SIMPLE);
                        }
                    }
                }
            }
            session.setRepeatingRequest(b.build(), previewCallback, handler);
        } catch (Exception ignored) { }
    }

    private void applyTorch() {
        try {
            String id = cameraId;
            if (id != null) {
                manager().setTorchMode(id, Boolean.TRUE.equals(flash.get()));
            }
        } catch (Exception ignored) { }
    }

    private void takePicture() {
        synchronized (lock) {
            if (device == null || session == null || reader == null) return;
            try {
                CaptureRequest.Builder b = device.createCaptureRequest(CameraDevice.TEMPLATE_STILL_CAPTURE);
                b.addTarget(reader.getSurface());
                b.addTarget(new Surface(getSurfaceTexture()));
                b.set(CaptureRequest.CONTROL_AF_MODE, CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_PICTURE);
                if (Boolean.TRUE.equals(flash.get())) {
                    b.set(CaptureRequest.FLASH_MODE, CaptureRequest.FLASH_MODE_TORCH);
                }
                session.capture(b.build(), new CameraCaptureSession.CaptureCallback() {
                    @Override public void onCaptureCompleted(CameraCaptureSession s, CaptureRequest req,
                                                             android.hardware.camera2.TotalCaptureResult result) {
                        synchronized (lock) { startRepeatingLocked(); }
                    }
                }, handler);
            } catch (Exception ignored) { }
        }
    }

    private void closeLocked() {
        try { if (session != null) session.close(); } catch (Exception ignored) { }
        session = null;
        try { if (device != null) device.close(); } catch (Exception ignored) { }
        device = null;
        try { if (reader != null) reader.close(); } catch (Exception ignored) { }
        reader = null;
    }

    @Override public void onSurfaceTextureAvailable(SurfaceTexture surface, int width, int height) {
        synchronized (lock) { openCameraLocked(); }
        configureTransform(width, height);
        applyTorch();
    }

    @Override public void onSurfaceTextureSizeChanged(SurfaceTexture surface, int width, int height) {
        configureTransform(width, height);
    }

    @Override public boolean onSurfaceTextureDestroyed(SurfaceTexture surface) {
        synchronized (lock) { closeLocked(); }
        return true;
    }

    @Override public void onSurfaceTextureUpdated(SurfaceTexture surface) { }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        // NO cerrar aqui: el renderer cachea esta vista entre rebuilds y la
        // superficie se recrea sola (onSurfaceTextureAvailable vuelve a abrir).
        // El cierre definitivo ocurre en onSurfaceTextureDestroyed.
    }
}
