package jinmen.server;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

/**
 * 每個新連線先讀第一批位元組，判斷是 WebSocket 升級請求還是普通 HTTP，
 * 然後分別路由到 ClientHandler 或 GameServer.serveHttp。
 */
public class ConnectionRouter implements Runnable {

    private final Socket     socket;
    private final GameServer server;

    public ConnectionRouter(Socket socket, GameServer server) {
        this.socket = socket;
        this.server = server;
    }

    @Override
    public void run() {
        try {
            InputStream  in  = socket.getInputStream();
            OutputStream out = socket.getOutputStream();

            // 讀首批位元組判斷協定
            byte[] buf = new byte[8192];
            int n = in.read(buf);
            if (n <= 0) { socket.close(); return; }
            String peek = new String(buf, 0, n, StandardCharsets.UTF_8);

            if (peek.contains("Upgrade: websocket") || peek.contains("Upgrade: WebSocket")) {
                // WebSocket 升級
                String key = extractHeader(peek, "Sec-WebSocket-Key");
                if (key == null) { socket.close(); return; }

                String accept = computeAccept(key);
                String resp = "HTTP/1.1 101 Switching Protocols\r\n"
                        + "Upgrade: websocket\r\n"
                        + "Connection: Upgrade\r\n"
                        + "Sec-WebSocket-Accept: " + accept + "\r\n\r\n";
                out.write(resp.getBytes(StandardCharsets.UTF_8));
                out.flush();

                PrintWriter writer = new PrintWriter(new ClientHandler.WsWriter(out));
                ClientHandler handler = new ClientHandler(socket, in, writer, server);
                handler.run();
            } else {
                // 普通 HTTP — 把已讀的位元組交回再讓 GameServer 處理
                // 重建含已讀資料的 InputStream
                InputStream combined = new SequenceInputStream(
                        new ByteArrayInputStream(buf, 0, n), in);
                server.serveHttpRaw(socket, combined, out);
            }
        } catch (Exception ignored) {
            try { socket.close(); } catch (IOException ignored2) {}
        }
    }

    private String extractHeader(String req, String name) {
        String lower = req.toLowerCase();
        String key   = name.toLowerCase() + ": ";
        int idx = lower.indexOf(key);
        if (idx < 0) return null;
        int start = idx + key.length();
        int end   = req.indexOf("\r\n", start);
        return end >= 0 ? req.substring(start, end).trim() : null;
    }

    private String computeAccept(String key) throws Exception {
        String combined = key + "258EAFA5-E914-47DA-95CA-C5AB0DC85B11";
        java.security.MessageDigest sha1 = java.security.MessageDigest.getInstance("SHA-1");
        byte[] hash = sha1.digest(combined.getBytes(StandardCharsets.UTF_8));
        return java.util.Base64.getEncoder().encodeToString(hash);
    }
}
