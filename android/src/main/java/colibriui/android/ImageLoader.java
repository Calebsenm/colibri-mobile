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
        iv.setTag(url);
        synchronized (MEMORY) {
            Bitmap cached = MEMORY.get(url);
            if (cached != null) {
                iv.setPadding(0, 0, 0, 0);
                iv.setImageBitmap(cached);
                if (crop) iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                return;
            }
        }
        File disk = diskFile(ctx, url);
        if (disk.exists() && disk.length() > 0) {
            Bitmap bmp = BitmapFactory.decodeFile(disk.getAbsolutePath());
            if (bmp != null) {
                synchronized (MEMORY) { MEMORY.put(url, bmp); }
                iv.setPadding(0, 0, 0, 0);
                iv.setImageBitmap(bmp);
                if (crop) iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                return;
            }
        }
        POOL.execute(() -> {
            try {
                HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(20000);
                conn.setInstanceFollowRedirects(true);
                byte[] bytes;
                try (InputStream in = conn.getInputStream()) {
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = in.read(buf)) != -1) baos.write(buf, 0, n);
                    bytes = baos.toByteArray();
                }
                Bitmap bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                if (bmp == null) return;
                synchronized (MEMORY) { MEMORY.put(url, bmp); }
                try (FileOutputStream fos = new FileOutputStream(disk)) {
                    fos.write(bytes);
                }
                MAIN.post(() -> {
                    if (url.equals(iv.getTag())) {
                        iv.setPadding(0, 0, 0, 0);
                        iv.setImageBitmap(bmp);
                        if (crop) iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    }
                });
            } catch (Exception ignored) {
                // Sin red / URL invalida: se queda el placeholder ya puesto.
            }
        });
    }
}
