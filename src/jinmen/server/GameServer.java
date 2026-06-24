package jinmen.server;

import jinmen.ui.ConsoleOutput;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class GameServer {

    private final int           wsPort;
    private final RoomManager   rooms;
    private final ConsoleOutput console;
    private       String        cachedHtml;
    private       File          resourcesDir;

    public GameServer(int wsPort, boolean consoleVisible) {
        this.wsPort  = wsPort;
        this.console = new ConsoleOutput(consoleVisible);
        this.rooms   = new RoomManager(console);
    }

    public void start() throws IOException {
        cachedHtml   = loadClientHtml();
        resourcesDir = locateResourcesDir();

        console.banner();
        console.log("伺服器啟動: 0.0.0.0:" + wsPort);
        console.log("玩家連入 -> http://<IP>:" + wsPort);
        console.log("支援單伺服器多場遊戲同時進行（每場最多 " + GameRoom.MAX_PLAYERS + " 人）");

        ServerSocket ss = new ServerSocket(wsPort);
        while (true) {
            Socket client = ss.accept();
            client.setTcpNoDelay(true);
            new Thread(new ConnectionRouter(client, this), "conn-" + client.getRemoteSocketAddress()).start();
        }
    }

    public GameRoom hostNewRoom() { return rooms.createRoom(); }
    public GameRoom findRoom(String code) { return rooms.find(code); }
    public void notifyRoomMaybeEmpty(GameRoom room) { rooms.reapIfEmpty(room); }

    // 供 ConnectionRouter 在判斷為 HTTP 後呼叫（已讀資料以 combined stream 傳入）
    void serveHttpRaw(Socket socket, InputStream in, OutputStream out) {
        try (socket) {
            String requestLine = readRequestLine(in);
            String path = parsePath(requestLine);
            serveByPath(path, out);
        } catch (IOException ignored) {}
    }

    private void serveByPath(String path, OutputStream out) throws IOException {
        if (path == null || path.equals("/") || path.equals("/index.html")) {
            byte[] body = cachedHtml.getBytes(StandardCharsets.UTF_8);
            writeHttpResponse(out, "200 OK", "text/html; charset=UTF-8", body);
            return;
        }
        if (path.startsWith("/resources/")) {
            String filename = path.substring("/resources/".length()).replace("..", "");
            File f = new File(resourcesDir, filename);
            if (!f.exists() || !f.isFile()) {
                writeHttpResponse(out, "404 Not Found", "text/plain", "404".getBytes());
                return;
            }
            byte[] body = java.nio.file.Files.readAllBytes(f.toPath());
            String mime = filename.endsWith(".png") ? "image/png"
                        : filename.endsWith(".jpg") || filename.endsWith(".jpeg") ? "image/jpeg"
                        : "application/octet-stream";
            writeHttpResponse(out, "200 OK", mime, body);
            return;
        }
        writeHttpResponse(out, "404 Not Found", "text/plain", "404".getBytes());
    }

    private void writeHttpResponse(OutputStream out, String status, String ct, byte[] body) throws IOException {
        String hdr = "HTTP/1.1 " + status + "\r\n"
                + "Content-Type: " + ct + "\r\n"
                + "Content-Length: " + body.length + "\r\n"
                + "Cache-Control: no-cache\r\n"
                + "Connection: close\r\n\r\n";
        out.write(hdr.getBytes(StandardCharsets.UTF_8));
        out.write(body);
        out.flush();
    }

    private String readRequestLine(InputStream in) throws IOException {
        ByteArrayOutputStream line = new ByteArrayOutputStream();
        int prev = -1, b;
        while ((b = in.read()) != -1) {
            line.write(b);
            if (prev == '\r' && b == '\n') break;
            prev = b;
        }
        // drain rest of headers
        int matched = 0;
        byte[] target = "\r\n\r\n".getBytes();
        while (matched < 4 && (b = in.read()) != -1) {
            if (b == target[matched]) matched++; else matched = (b == target[0]) ? 1 : 0;
        }
        return line.toString(StandardCharsets.UTF_8).trim();
    }

    private String parsePath(String requestLine) {
        String[] parts = requestLine.split("\\s+");
        if (parts.length < 2) return null;
        String path = parts[1];
        int q = path.indexOf('?');
        if (q >= 0) path = path.substring(0, q);
        try { return URLDecoder.decode(path, StandardCharsets.UTF_8); }
        catch (Exception e) { return path; }
    }

    private String loadClientHtml() throws IOException {
        InputStream is = getClass().getResourceAsStream("/client.html");
        if (is != null) return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        File f = new File("client.html");
        if (f.exists()) return java.nio.file.Files.readString(f.toPath());
        throw new IOException("client.html not found");
    }

    private File locateResourcesDir() {
        File f = new File("resources");
        if (f.isDirectory()) return f;
        return new File("out/resources");
    }
}
