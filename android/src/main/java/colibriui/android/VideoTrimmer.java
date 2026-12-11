package colibriui.android;

import android.content.Context;
import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMuxer;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.ByteBuffer;

/**
 * Recorte real de video con MediaExtractor + MediaMuxer (sin reencodificar:
 * copia de paquetes del track de video entre startMs y endMs).
 * Pensado para llamarse desde un hilo en segundo plano.
 */
public final class VideoTrimmer {
    private VideoTrimmer() {}

    /** Descarga (si es URL http) o resuelve la ruta local y devuelve el File fuente. */
    public static File resolveSource(Context ctx, String urlOrPath) throws IOException {
        if (!urlOrPath.startsWith("http")) return new File(urlOrPath);
        File dir = new File(ctx.getCacheDir(), "pulse_media");
        if (!dir.exists()) dir.mkdirs();
        File out = new File(dir, "sample_" + Math.abs(urlOrPath.hashCode()) + ".mp4");
        if (out.exists() && out.length() > 0) return out;
        HttpURLConnection conn = (HttpURLConnection) new URL(urlOrPath).openConnection();
        conn.setConnectTimeout(15000);
        conn.setReadTimeout(60000);
        try (InputStream in = conn.getInputStream(); FileOutputStream fos = new FileOutputStream(out)) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) != -1) fos.write(buf, 0, n);
        }
        return out;
    }

    /** Recorta [startMs, endMs] a un MP4 nuevo; devuelve el fichero de salida. */
    public static File trim(Context ctx, File source, long startMs, long endMs) throws IOException {
        File dir = new File(ctx.getCacheDir(), "pulse_media");
        if (!dir.exists()) dir.mkdirs();
        File out = new File(dir, "trim_" + System.currentTimeMillis() + ".mp4");

        MediaExtractor extractor = new MediaExtractor();
        MediaMuxer muxer = null;
        try {
            extractor.setDataSource(source.getAbsolutePath());
            int track = -1;
            MediaFormat format = null;
            for (int i = 0; i < extractor.getTrackCount(); i++) {
                MediaFormat f = extractor.getTrackFormat(i);
                String mime = f.getString(MediaFormat.KEY_MIME);
                if (mime != null && mime.startsWith("video/")) {
                    track = i;
                    format = f;
                    break;
                }
            }
            if (track < 0 || format == null) throw new IOException("Sin pista de video en " + source.getName());

            muxer = new MediaMuxer(out.getAbsolutePath(), MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
            int outTrack = muxer.addTrack(format);
            muxer.start();
            extractor.selectTrack(track);
            extractor.seekTo(startMs * 1000L, MediaExtractor.SEEK_TO_CLOSEST_SYNC);

            MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
            ByteBuffer buffer = ByteBuffer.allocate(1024 * 1024);
            long endUs = endMs * 1000L;
            while (true) {
                int size = extractor.readSampleData(buffer, 0);
                if (size < 0) break;
                long pts = extractor.getSampleTime();
                if (pts > endUs) break;
                info.offset = 0;
                info.size = size;
                info.presentationTimeUs = Math.max(0, pts - startMs * 1000L);
                info.flags = extractor.getSampleFlags();
                muxer.writeSampleData(outTrack, buffer, info);
                extractor.advance();
            }
            return out;
        } finally {
            try { extractor.release(); } catch (Exception ignored) { }
            try { if (muxer != null) muxer.stop(); } catch (Exception ignored) { }
            try { if (muxer != null) muxer.release(); } catch (Exception ignored) { }
        }
    }
}
