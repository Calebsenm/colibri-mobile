package colibriui.core.net;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;


import javax.net.ssl.SSLSocketFactory;

/**
 * Cliente WebSocket minimo en Java puro (sin dependencias): handshake
 * RFC 6455, envio de texto enmascarado (como manda el protocolo para
 * clientes), lectura de frames del servidor (text/ping/close), ping/pong
 * y cierre limpio. Soporta ws:// y wss://. Pensado para chat en vivo,
 * telemetria y streaming ligero de frames/JSON.
 *
 * <p>Los callbacks llegan en el hilo lector propio: si van a tocar UI,
 * haz hop al hilo principal (en colibriUI, los State ya publican al
 * hilo UI via AndroidHost).
 */
public final class WebSocket implements AutoCloseable {

    public interface Listener {
        default void onOpen() {}
        default void onMessage(String text) {}
        default void onClose(String reason) {}
        default void onError(Exception error) {}
    }

    private static final String GUID = "258EAFA5-E914-47DA-95CA-C5AB0DC85B11";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final Socket socket;
    private final OutputStream out;
    private final Listener listener;
    private final Thread readerThread;
    private volatile boolean closed;

    private WebSocket(Socket socket, OutputStream out, Listener listener) {
        this.socket = socket;
        this.out = out;
        this.listener = listener;
        this.readerThread = new Thread(this::readLoop, "colibri-ws-reader");
        this.readerThread.setDaemon(true);
    }

    /** Conecta y devuelve el cliente (el handshake ocurre antes de retornar). */
    public static WebSocket connect(String url, Listener listener) throws IOException {
        URI uri = URI.create(url);
        String scheme = uri.getScheme() == null ? "ws" : uri.getScheme().toLowerCase();
        boolean secure = scheme.equals("wss");
        String host = uri.getHost();
        int port = uri.getPort() > 0 ? uri.getPort() : (secure ? 443 : 80);
        String path = uri.getRawPath() == null || uri.getRawPath().isEmpty() ? "/" : uri.getRawPath();
        if (uri.getRawQuery() != null) path += "?" + uri.getRawQuery();

        Socket socket = secure
            ? SSLSocketFactory.getDefault().createSocket(host, port)
            : new Socket(host, port);
        OutputStream out = socket.getOutputStream();
        InputStream in = socket.getInputStream();

        byte[] keyBytes = new byte[16];
        RANDOM.nextBytes(keyBytes);
        String key = encodeBase64(keyBytes);
        String request = "GET " + path + " HTTP/1.1\r\n"
            + "Host: " + host + ":" + port + "\r\n"
            + "Upgrade: websocket\r\n"
            + "Connection: Upgrade\r\n"
            + "Sec-WebSocket-Key: " + key + "\r\n"
            + "Sec-WebSocket-Version: 13\r\n\r\n";
        out.write(request.getBytes(StandardCharsets.UTF_8));
        out.flush();

        // Leer cabeceras de respuesta hasta \r\n\r\n y validar 101 + accept.
        ByteArrayOutputStream head = new ByteArrayOutputStream();
        int matched = 0;
        byte[] terminator = {'\r', '\n', '\r', '\n'};
        int b;
        while ((b = in.read()) != -1) {
            head.write(b);
            matched = (b == terminator[matched]) ? matched + 1 : (b == '\r' ? 1 : 0);
            if (matched == 4) break;
            if (head.size() > 16384) throw new IOException("Cabecera WebSocket demasiado grande");
        }
        String headText = head.toString(StandardCharsets.UTF_8);
        if (!headText.startsWith("HTTP/1.1 101")) {
            socket.close();
            throw new IOException("Handshake rechazado: " + headText.lines().findFirst().orElse("sin respuesta"));
        }
        String expectedAccept = acceptKey(key);
        if (!headText.contains(expectedAccept)) {
            socket.close();
            throw new IOException("Sec-WebSocket-Accept no coincide");
        }

        WebSocket ws = new WebSocket(socket, out, listener);
        ws.readerThread.start();
        listener.onOpen();
        return ws;
    }

    /** Base64 propio (java.util.Base64 es API 26+; el framework soporta API 24+). */
    static String encodeBase64(byte[] data) {
        char[] table = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"
            .toCharArray();
        StringBuilder out = new StringBuilder((data.length + 2) / 3 * 4);
        for (int i = 0; i < data.length; i += 3) {
            int b0 = data[i] & 0xFF;
            int b1 = i + 1 < data.length ? data[i + 1] & 0xFF : 0;
            int b2 = i + 2 < data.length ? data[i + 2] & 0xFF : 0;
            out.append(table[b0 >> 2]);
            out.append(table[((b0 & 0x03) << 4) | (b1 >> 4)]);
            out.append(i + 1 < data.length ? table[((b1 & 0x0F) << 2) | (b2 >> 6)] : '=');
            out.append(i + 2 < data.length ? table[b2 & 0x3F] : '=');
        }
        return out.toString();
    }

    private static String acceptKey(String clientKey) {
        try {
            MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
            byte[] digest = sha1.digest((clientKey + GUID).getBytes(StandardCharsets.UTF_8));
            return encodeBase64(digest);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    /** Envia un mensaje de texto (frame FIN=1, opcode=1, enmascarado). */
    public synchronized void send(String text) {
        if (closed) return;
        byte[] payload = text.getBytes(StandardCharsets.UTF_8);
        byte[] mask = new byte[4];
        RANDOM.nextBytes(mask);
        try {
            ByteArrayOutputStream frame = new ByteArrayOutputStream();
            frame.write(0x81);
            writeLength(frame, payload.length, mask);
            frame.write(mask);
            for (int i = 0; i < payload.length; i++) {
                frame.write(payload[i] ^ mask[i % 4]);
            }
            out.write(frame.toByteArray());
            out.flush();
        } catch (IOException e) {
            listener.onError(e);
            closeQuietly();
        }
    }

    private static void writeLength(ByteArrayOutputStream frame, long len, byte[] mask) throws IOException {
        int maskBit = 0x80;
        if (len < 126) {
            frame.write(maskBit | (int) len);
        } else if (len <= 0xFFFF) {
            frame.write(maskBit | 126);
            frame.write((int) (len >> 8) & 0xFF);
            frame.write((int) len & 0xFF);
        } else {
            frame.write(maskBit | 127);
            for (int shift = 56; shift >= 0; shift -= 8) {
                frame.write((int) (len >> shift) & 0xFF);
            }
        }
    }

    private void readLoop() {
        try {
            InputStream in = socket.getInputStream();
            byte[] header = new byte[2];
            while (!closed) {
                if (!readFully(in, header)) break;
                int opcode = header[0] & 0x0F;
                boolean fin = (header[0] & 0x80) != 0;
                boolean masked = (header[1] & 0x80) != 0;
                long len = header[1] & 0x7F;
                if (len == 126) {
                    byte[] ext = readN(in, 2);
                    if (ext == null) break;
                    len = ((ext[0] & 0xFF) << 8) | (ext[1] & 0xFF);
                } else if (len == 127) {
                    byte[] ext = readN(in, 8);
                    if (ext == null) break;
                    len = 0;
                    for (byte x : ext) len = (len << 8) | (x & 0xFFL);
                }
                byte[] mask = masked ? readN(in, 4) : null;
                if (masked && mask == null) break;
                byte[] payload = readN(in, (int) len);
                if (payload == null) break;
                if (masked) {
                    for (int i = 0; i < payload.length; i++) payload[i] ^= mask[i % 4];
                }
                switch (opcode) {
                    case 1, 2 -> listener.onMessage(new String(payload, StandardCharsets.UTF_8));
                    case 9 -> sendPong(payload);
                    case 8 -> {
                        String reason = new String(payload, StandardCharsets.UTF_8);
                        closeQuietly();
                        listener.onClose(reason);
                        return;
                    }
                    default -> { /* ping extendido/continuacion: ignorar en este cliente simple */ }
                }
                if (!fin) {
                    // Continuacion fragmentada: se lee el resto como mensajes
                    // independientes (suficiente para chat/JSON pequeno).
                }
            }
        } catch (Exception e) {
            if (!closed) listener.onError(e);
        } finally {
            closeQuietly();
        }
    }

    private void sendPong(byte[] payload) {
        synchronized (this) {
            try {
                ByteArrayOutputStream frame = new ByteArrayOutputStream(payload.length + 14);
                frame.write(0x8A);
                writeLength(frame, payload.length, null);
                frame.write(payload);
                out.write(frame.toByteArray());
                out.flush();
            } catch (Exception ignored) { }
        }
    }

    private static boolean readFully(InputStream in, byte[] buf) throws IOException {
        int read = 0;
        while (read < buf.length) {
            int n = in.read(buf, read, buf.length - read);
            if (n == -1) return false;
            read += n;
        }
        return true;
    }

    private static byte[] readN(InputStream in, int n) throws IOException {
        byte[] buf = new byte[n];
        return readFully(in, buf) ? buf : null;
    }

    @Override
    public void close() {
        if (closed) return;
        closed = true;
        try {
            synchronized (this) {
                out.write(new byte[]{(byte) 0x88, (byte) 0x80, 0, 0, 0, 0});
                out.flush();
            }
        } catch (Exception ignored) { }
        closeQuietly();
    }

    private void closeQuietly() {
        closed = true;
        try { socket.close(); } catch (Exception ignored) { }
    }

    public boolean isClosed() { return closed; }
}
