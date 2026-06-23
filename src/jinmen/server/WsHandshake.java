package jinmen.server;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

public class WsHandshake {

    private static final String WS_MAGIC = "258EAFA5-E914-47DA-95CA-C5AB0DC85B11";

    public static boolean tryUpgrade(Socket socket, InputStream in, OutputStream out)
            throws Exception {
        byte[] buf = new byte[8192];
        int n = in.read(buf);
        if (n <= 0) return false;
        String req = new String(buf, 0, n, StandardCharsets.UTF_8);

        if (!req.contains("Upgrade: websocket") && !req.contains("Upgrade: WebSocket")) {
        handleHttp(req, out);
            return false;
        }

        String key = extractHeader(req, "Sec-WebSocket-Key");
        if (key == null) { socket.close(); return false; }

        String accept = computeAccept(key);
        String resp = "HTTP/1.1 101 Switching Protocols\r\n"
                    + "Upgrade: websocket\r\n"
                    + "Connection: Upgrade\r\n"
                    + "Sec-WebSocket-Accept: " + accept + "\r\n\r\n";
        out.write(resp.getBytes(StandardCharsets.UTF_8));
        out.flush();
        return true;
    }

    private static void handleHttp(String req, OutputStream out) throws IOException {
        // we'll serve the static html from httpfileserver; nothing here
    }

    private static String extractHeader(String req, String name) {
        String lower  = req.toLowerCase();
        String lname  = name.toLowerCase() + ": ";
        int idx = lower.indexOf(lname);
        if (idx < 0) return null;
        int start = idx + lname.length();
        int end   = req.indexOf("\r\n", start);
        return req.substring(start, end).trim();
    }

    private static String computeAccept(String key) throws Exception {
        String combined = key + WS_MAGIC;
        MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
        byte[] hash = sha1.digest(combined.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(hash);
    }
}
