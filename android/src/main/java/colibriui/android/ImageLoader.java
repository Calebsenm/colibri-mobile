package colibriui.android;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageView;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Cargador de imagenes de red con cache en memoria (LRU) y disco:
 * descarga en background, decodifica y publica en el hilo principal.
 * Si la URL ya esta en cache, la imagen se pone al instante.
 */
final class ImageLoader {
    private ImageLoader() {}

    private static final int MAX_MEMORY = 32;
    private static final ExecutorService POOL = Executors.newFixedThreadPool(3);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static final Map<String, Bitmap> MEMORY = new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Bitmap> eldest) {
            return size() > MAX_MEMORY;
        }
    };

    /** Descargas en curso por URL: vistas esperando con su ScaleType deseado. */
    private static final java.util.Map<String, java.util.Map<ImageView, ImageView.ScaleType>> PENDING =
        new java.util.HashMap<>();

    private static File diskFile(Context ctx, String url) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                .digest(url.getBytes(StandardCharsets.UTF_8));
            StringBuilder name = new StringBuilder();
            for (byte b : digest) name.append(String.format("%02x", b));
            File dir = new File(ctx.getCacheDir(), "colibri_images");
            if (!dir.exists()) dir.mkdirs();
            return new File(dir, name.toString() + ".img");
        } catch (Exception e) {
            return new File(ctx.getCacheDir(), "img_" + Math.abs(url.hashCode()) + ".img");
        }
    }

    static void loadInto(Context ctx, ImageView iv, String url, boolean crop) {
        loadInto(ctx, iv, url, crop ? ImageView.ScaleType.CENTER_CROP : null);
    }

    /** Como el de boolean: {@code scaleType} null = no tocar la escala actual. */
    static void loadInto(Context ctx, ImageView iv, String url, ImageView.ScaleType scaleType) {
        iv.setTag(url);
        synchronized (MEMORY) {
            Bitmap cached = MEMORY.get(url);
            if (cached != null) {
                iv.setPadding(0, 0, 0, 0);
                iv.setBackground(null);
                iv.setImageBitmap(cached);
                if (scaleType != null) iv.setScaleType(scaleType);
                return;
            }
        }
        File disk = diskFile(ctx, url);
        if (disk.exists() && disk.length() > 0) {
            Bitmap bmp = BitmapFactory.decodeFile(disk.getAbsolutePath());
            if (bmp != null) {
                synchronized (MEMORY) { MEMORY.put(url, bmp); }
                iv.setPadding(0, 0, 0, 0);
                iv.setBackground(null);
                iv.setImageBitmap(bmp);
                if (scaleType != null) iv.setScaleType(scaleType);
                return;
            }
        }
        // Deduplicar: si ya hay descarga en curso para esta URL, esta vista
        // espera su resultado en vez de lanzar otra (con rebuild-total, cada
        // tecla/rebuild relanzaba la descarga de la misma imagen).
        synchronized (PENDING) {
            java.util.Map<ImageView, ImageView.ScaleType> waiters = PENDING.get(url);
            if (waiters != null) {
                waiters.put(iv, scaleType);
                return;
            }
            java.util.Map<ImageView, ImageView.ScaleType> first = new java.util.IdentityHashMap<>();
            first.put(iv, scaleType);
            PENDING.put(url, first);
        }
        POOL.execute(() -> {
            Bitmap bmp = null;
            byte[] bytes = null;
            try {
                HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(20000);
                conn.setInstanceFollowRedirects(true);
                try (InputStream in = conn.getInputStream()) {
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = in.read(buf)) != -1) baos.write(buf, 0, n);
                    bytes = baos.toByteArray();
                }
                bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
            } catch (Exception ignored) {
                // Sin red / URL invalida: las vistas esperan conservan el placeholder.
            }
            java.util.Map<ImageView, ImageView.ScaleType> waiters;
            synchronized (PENDING) { waiters = PENDING.remove(url); }
            if (bmp != null) {
                synchronized (MEMORY) { MEMORY.put(url, bmp); }
                if (bytes != null) {
                    try (FileOutputStream fos = new FileOutputStream(disk)) {
                        fos.write(bytes);
                    } catch (Exception ignored) { }
                }
                final Bitmap result = bmp;
                MAIN.post(() -> {
                    if (waiters == null) return;
                    for (java.util.Map.Entry<ImageView, ImageView.ScaleType> e : waiters.entrySet()) {
                        ImageView target = e.getKey();
                        if (url.equals(target.getTag())) {
                            target.setPadding(0, 0, 0, 0);
                            target.setBackground(null);
                            target.setImageBitmap(result);
                            if (e.getValue() != null) target.setScaleType(e.getValue());
                        }
                    }
                });
            }
        });
    }
}
