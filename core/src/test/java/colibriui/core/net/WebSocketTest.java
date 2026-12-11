package colibriui.core.net;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;

/** Test end-to-end del cliente WebSocket contra un servidor minimo en el mismo proceso. */
class WebSocketTest {

    @Test
    void echoesMessagesOverRealSocket() throws Exception {
        ServerSocket server = new ServerSocket(0);
        int port = server.getLocalPort();
        Thread serverThread = new Thread(() -> serveOnce(server));
        serverThread.setDaemon(true);
        serverThread.start();

        List<String> received = new ArrayList<>();
        CountDownLatch opened = new CountDownLatch(1);
        CountDownLatch echoed = new CountDownLatch(1);

        WebSocket ws = WebSocket.connect("ws://127.0.0.1:" + port + "/chat", new WebSocket.Listener() {
            @Override public void onOpen() { opened.countDown(); }
            @Override public void onMessage(String text) {
                synchronized (received) { received.add(text); }
                if (text.equals("echo:hola")) echoed.countDown();
            }
        });

        assertTrue(opened.await(5, TimeUnit.SECONDS), "handshake");
        ws.send("hola");
        assertTrue(echoed.await(5, TimeUnit.SECONDS), "eco recibido");
        synchronized (received) {
            assertEquals(List.of("echo:hola"), received);
        }
        ws.close();
        server.close();
    }

    /** Servidor minimo RFC6455: handshake + eco de frames de texto. */
    private static void serveOnce(ServerSocket server) {
        try (Socket socket = server.accept()) {
            InputStream in = socket.getInputStream();
            OutputStream out = socket.getOutputStream();
            // Leer cabeceras hasta linea en blanco, extraer Sec-WebSocket-Key.
            StringBuilder head = new StringBuilder();
            int matched = 0;
            byte[] term = {'\r', '\n', '\r', '\n'};
            int b;
            while ((b = in.read()) != -1) {
                head.append((char) b);
                matched = (b == term[matched]) ? matched + 1 : (b == '\r' ? 1 : 0);
                if (matched == 4) break;
            }
            String key = null;
            for (String line : head.toString().split("\r\n")) {
                if (line.toLowerCase().startsWith("sec-websocket-key:"))
                    key = line.substring(line.indexOf(':') + 1).trim();
            }
            String accept = Base64.getEncoder().encodeToString(MessageDigest.getInstance("SHA-1")
                .digest((key + "258EAFA5-E914-47DA-95CA-C5AB0DC85B11").getBytes(StandardCharsets.UTF_8)));
            String response = "HTTP/1.1 101 Switching Protocols\r\n"
                + "Upgrade: websocket\r\nConnection: Upgrade\r\n"
                + "Sec-WebSocket-Accept: " + accept + "\r\n\r\n";
            out.write(response.getBytes(StandardCharsets.UTF_8));
            out.flush();

            byte[] hdr = new byte[2];
            while (true) {
                if (!readFully(in, hdr)) return;
                int opcode = hdr[0] & 0x0F;
                boolean masked = (hdr[1] & 0x80) != 0;
                long len = hdr[1] & 0x7F;
                if (len == 126) {
                    byte[] ext = readN(in, 2);
                    if (ext == null) return;
                    len = ((ext[0] & 0xFF) << 8) | (ext[1] & 0xFF);
                } else if (len == 127) {
                    byte[] ext = readN(in, 8);
                    if (ext == null) return;
                    len = 0;
                    for (byte x : ext) len = (len << 8) | (x & 0xFFL);
                }
                byte[] mask = masked ? readN(in, 4) : null;
                byte[] payload = readN(in, (int) len);
                if (payload == null) return;
                if (masked) {
                    for (int i = 0; i < payload.length; i++) payload[i] ^= mask[i % 4];
                }
                if (opcode == 8) return;
                if (opcode == 1 || opcode == 2) {
                    byte[] echo = ("echo:" + new String(payload, StandardCharsets.UTF_8))
                        .getBytes(StandardCharsets.UTF_8);
                    ByteArrayOut(echo, out);
                }
            }
        } catch (Exception ignored) {
            // fin del test
        }
    }

    private static void ByteArrayOut(byte[] payload, OutputStream out) throws Exception {
        out.write(0x81);
        if (payload.length < 126) {
            out.write(payload.length);
        } else {
            out.write(126);
            out.write((payload.length >> 8) & 0xFF);
            out.write(payload.length & 0xFF);
        }
        out.write(payload);
        out.flush();
    }

    private static byte[] readN(InputStream in, int n) throws Exception {
        byte[] buf = new byte[n];
        return readFully(in, buf) ? buf : null;
    }

    private static boolean readFully(InputStream in, byte[] buf) throws Exception {
        int read = 0;
        while (read < buf.length) {
            int n = in.read(buf, read, buf.length - read);
            if (n == -1) return false;
            read += n;
        }
        return true;
    }
}
