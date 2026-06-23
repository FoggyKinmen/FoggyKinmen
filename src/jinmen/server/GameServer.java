package jinmen.server;

import jinmen.ui.ConsoleOutput;

import java.io.*;
import java.net.*;

public class GameServer {

    private final int           wsPort;
    private final RoomManager   rooms;
    private final ConsoleOutput console;

    public GameServer(int wsPort, boolean consoleVisible) {
        this.wsPort  = wsPort;
        this.console = new ConsoleOutput(consoleVisible);
        this.rooms   = new RoomManager(console);
    }

    public void start() throws IOException {
        String html = loadClientHtml();
        File   res  = locateResourcesDir();
        Thread http = new Thread(new HttpFileServer(wsPort + 1, html, res), "http-server");
        http.setDaemon(true);
        http.start();

        console.banner();
        console.log("WebSocket 伺服器啟動: ws://0.0.0.0:" + wsPort);
        console.log("瀏覽器連入 → http://localhost:" + (wsPort + 1));
        console.log("支援單伺服器多場遊戲同時進行（每場房間最多 " + GameRoom.MAX_PLAYERS + " 人）");
        console.log("等待玩家連線（主持新房間 / 以代碼加入既有房間）…");

        ServerSocket ss = new ServerSocket(wsPort);
        while (true) {
            Socket client = ss.accept();
            client.setTcpNoDelay(true);
            ClientHandler handler = new ClientHandler(client, this);
            new Thread(handler, "client-" + client.getRemoteSocketAddress()).start();
        }
    }

    public GameRoom hostNewRoom() {
        return rooms.createRoom();
    }

    public GameRoom findRoom(String code) {
        return rooms.find(code);
    }

    public void notifyRoomMaybeEmpty(GameRoom room) {
        rooms.reapIfEmpty(room);
    }

    private String loadClientHtml() throws IOException {
        InputStream is = getClass().getResourceAsStream("/client.html");
        if (is != null) return new String(is.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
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
