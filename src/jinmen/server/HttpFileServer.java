package jinmen.server;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

public class HttpFileServer implements Runnable {

    private final int    port;
    private final String htmlContent;
    private final File   resourcesDir;

    public HttpFileServer(int port, String htmlContent, File resourcesDir) {
        this.port         = port;
        this.htmlContent  = htmlContent;
        this.resourcesDir = resourcesDir;
    }

    @Override
    public void run() {
        try (ServerSocket ss = new ServerSocket(port)) {
            while (!Thread.currentThread().isInterrupted()) {
                Socket client = ss.accept();
                new Thread(() -> handleClient(client)).start();
            }
        } catch (IOException e) {
            System.err.println("[HttpServer] stopped: " + e.getMessage());
        }
    }

    private void handleClient(Socket socket) {
        try (socket;
             InputStream  in  = socket.getInputStream();
             OutputStream out = socket.getOutputStream()) {

            String requestLine = readRequestLine(in);
            String path = parsePath(requestLine);

            if (path == null || path.equals("/") || path.equals("/index.html")) {
                sendText(out, 200, "text/html; charset=UTF-8", htmlContent.getBytes(StandardCharsets.UTF_8));
                return;
            }

            if (path.startsWith("/resources/")) {
                serveResource(out, path.substring("/resources/".length()));
                return;
            }

            send404(out);
        } catch (IOException ignored) {}
    }

    private void serveResource(OutputStream out, String filename) throws IOException {
        filename = filename.replace("..", "");
        File f = new File(resourcesDir, filename);
        if (!f.exists() || !f.isFile()) {
            send404(out);
            return;
        }
        byte[] body = Files.readAllBytes(f.toPath());
        String mime = mimeFor(filename);
        sendText(out, 200, mime, body);
    }

    private String mimeFor(String filename) {
        String lower = filename.toLowerCase();
        if (lower.endsWith(".png"))  return "image/png";
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
        if (lower.endsWith(".gif"))  return "image/gif";
        if (lower.endsWith(".svg"))  return "image/svg+xml";
        return "application/octet-stream";
    }

    private void sendText(OutputStream out, int code, String contentType, byte[] body) throws IOException {
        String status = code == 200 ? "200 OK" : "404 Not Found";
        String header = "HTTP/1.1 " + status + "\r\n"
                + "Content-Type: " + contentType + "\r\n"
                + "Content-Length: " + body.length + "\r\n"
                + "Cache-Control: no-cache\r\n"
                + "Connection: close\r\n\r\n";
        out.write(header.getBytes(StandardCharsets.UTF_8));
        out.write(body);
        out.flush();
    }

    private void send404(OutputStream out) throws IOException {
        byte[] body = "404 Not Found".getBytes(StandardCharsets.UTF_8);
        sendText(out, 404, "text/plain; charset=UTF-8", body);
    }

    private String readRequestLine(InputStream in) throws IOException {
        ByteArrayOutputStream lineBuf = new ByteArrayOutputStream();
        int prev = -1, b;
        while ((b = in.read()) != -1) {
            lineBuf.write(b);
            if (prev == '\r' && b == '\n') break;
            prev = b;
        }
        String line = lineBuf.toString(StandardCharsets.UTF_8).trim();

        ByteArrayOutputStream rest = new ByteArrayOutputStream();
        int matched = 0;
        byte[] target = "\r\n\r\n".getBytes();
        while (matched < 4 && (b = in.read()) != -1) {
            rest.write(b);
            if (b == target[matched]) matched++;
            else matched = (b == target[0]) ? 1 : 0;
        }
        return line;
    }

    private String parsePath(String requestLine) {
        String[] parts = requestLine.split("\\s+");
        if (parts.length < 2) return null;
        String path = parts[1];
        int q = path.indexOf('?');
        if (q >= 0) path = path.substring(0, q);
        try {
            return URLDecoder.decode(path, StandardCharsets.UTF_8);
        } catch (Exception e) {
            return path;
        }
    }
}
