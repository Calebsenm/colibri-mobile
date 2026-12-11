package colibriui.android;

import android.content.Context;
import android.graphics.Matrix;
import android.graphics.SurfaceTexture;
import android.media.MediaPlayer;
import android.view.Surface;
import android.view.TextureView;

/**
 * Reproductor de video sobre TextureView + MediaPlayer.
 *
 * <p>Por que no VideoView: su superficie se limpia en cada loop/seek, asi que
 * al terminar un video remoto se ve un destello negro de ~2s mientras vuelve
 * a bufferar. La TextureView conserva el ultimo frame durante ese hueco.
 * Ademas permite recortar (center-crop) con la misma matematica que el
 * preview de camara, sin deformar.</p>
 *
 * <p>El mismo MediaPlayer sobrevive a que la vista se desacople/reacople en
 * los rebuilds del renderer (cache de vistas): solo se cambia la Surface.</p>
 */
final class VideoPlayerView extends TextureView implements TextureView.SurfaceTextureListener {

    private final String url;
    private MediaPlayer player;
    private Surface currentSurface;
    private SurfaceTexture currentTexture;
    private boolean prepared;
    private boolean released;
    private boolean resumeWhenShown;
    private int videoWidth;
    private int videoHeight;

    VideoPlayerView(Context ctx, String url) {
        super(ctx);
        this.url = url;
        setSurfaceTextureListener(this);
    }

    @Override
    public void onSurfaceTextureAvailable(SurfaceTexture surface, int width, int height) {
        boolean sameTexture = surface == currentTexture;
        currentTexture = surface;
        Surface s = new Surface(surface);
        try {
            if (player == null) {
                player = new MediaPlayer();
                player.setDataSource(url);
                player.setSurface(s);
                currentSurface = s;
                player.setLooping(true);
                player.setOnPreparedListener(mp -> {
                    prepared = true;
                    videoWidth = mp.getVideoWidth();
                    videoHeight = mp.getVideoHeight();
                    applyTransform();
                    mp.start();
                });
                player.setOnVideoSizeChangedListener((mp, w, h) -> {
                    videoWidth = w;
                    videoHeight = h;
                    applyTransform();
                });
                player.setOnErrorListener((mp, what, extra) -> {
                    android.util.Log.e("colibri-video",
                        "Error video what=" + what + " extra=" + extra + " url=" + url);
                    return true;
                });
                player.prepareAsync();
            } else if (!sameTexture) {
                // Reacople con superficie nueva de verdad: relevar el Surface
                // (si es la misma textura conservada, no se toca nada y el
                // player sigue sin hueco).
                player.setSurface(s);
                if (currentSurface != null) currentSurface.release();
                currentSurface = s;
                if (prepared) player.start();
            }
            if (resumeWhenShown && prepared && player != null) {
                resumeWhenShown = false;
                player.start();
            }
        } catch (Exception e) {
            android.util.Log.e("colibri-video", "Error iniciando video url=" + url, e);
        }
    }

    @Override
    public void onSurfaceTextureSizeChanged(SurfaceTexture surface, int width, int height) {
        applyTransform();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        // Al asentar el layout final, recalcular el recorte con el tamano real.
        applyTransform();
    }

    @Override
    public boolean onSurfaceTextureDestroyed(SurfaceTexture surface) {
        // Devolver false: no liberar la SurfaceTexture al desacoplar en un
        // rebuild; el player conserva su superficie y sigue sin hueco negro.
        return false;
    }

    @Override
    public void onSurfaceTextureUpdated(SurfaceTexture surface) {
        // Sin trabajo por frame.
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        // Pausa demorada: un rebuild desacopla/reacopla en ~70ms (no pausa),
        // pero si la vista sale de verdad (cambio de pestana, pop) a los
        // 600ms sigue desacoplada y pausamos (nada de audio en segundo plano).
        postDelayed(() -> {
            if (!isAttachedToWindow()) pauseForLifecycle();
        }, 600);
    }

    /** Pausa si estaba sonando (la reanuda resumeForLifecycle). */
    void pauseForLifecycle() {
        try {
            if (player != null && prepared && player.isPlaying()) {
                resumeWhenShown = true;
                player.pause();
            }
        } catch (Exception ignored) { }
    }

    /** Reanuda si pauseForLifecycle lo pauso. */
    void resumeForLifecycle() {
        try {
            if (resumeWhenShown && player != null && prepared) {
                resumeWhenShown = false;
                player.start();
            }
        } catch (Exception ignored) { }
    }

    /** Center-crop: escala uniforme hasta llenar, recortando (sin deformar). */
    private void applyTransform() {
        int vw = getWidth(), vh = getHeight();
        if (vw == 0 || vh == 0 || videoWidth <= 0 || videoHeight <= 0) return;
        float scale = Math.max((float) vw / videoWidth, (float) vh / videoHeight);
        Matrix m = new Matrix();
        m.setScale(scale, scale, vw / 2f, vh / 2f);
        setTransform(m);
    }

    /** Libera el player (la vista cacheada lo hace al salir de pantalla si aplica). */
    void release() {
        if (released) return;
        released = true;
        try {
            if (player != null) player.release();
            if (currentSurface != null) currentSurface.release();
        } catch (Exception ignored) { }
        player = null;
        prepared = false;
    }
}
