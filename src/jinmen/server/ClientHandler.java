package jinmen.server;

import java.io.*;
import java.net.Socket;

public class ClientHandler implements Runnable {

    private final Socket         socket;
    private final GameServer     server;
    private       PrintWriter    writer;
    private       boolean        running = true;

    private GameRoom room;
    private int      seat = -1;

    public ClientHandler(Socket socket, GameServer server) {
        this.socket = socket;
        this.server = server;
    }

    @Override
    public void run() {
        try {
            InputStream  in  = socket.getInputStream();
            OutputStream out = socket.getOutputStream();

            boolean upgraded = WsHandshake.tryUpgrade(socket, in, out);
            if (!upgraded) {
                socket.close();
                return;
            }

            writer = new PrintWriter(new WsWriter(out));

            while (running && !socket.isClosed()) {
                WsFrame frame = WsFrame.read(in);
                if (frame == null) break;

                switch (frame.opcode) {
                    case TEXT -> onText(frame.text);
                    case CLOSE -> { running = false; }
                    case PING  -> WsFrame.writePong(out, new byte[0]);
                    default    -> {}
                }
            }

        } catch (Exception e) {
            //connection lost
        } finally {
            if (room != null) {
                room.onDisconnect(seat);
                server.notifyRoomMaybeEmpty(room);
            }
            try { socket.close(); } catch (IOException ignored) {}
        }
    }

    private void onText(String json) {
        if (room == null) {
            String type = Msg.field(json, "type");
            String name = Msg.field(json, "name");
            if (Msg.C_HOST_ROOM.equals(type)) {
                assignRoom(server.hostNewRoom(), name);
            } else if (Msg.C_JOIN_ROOM.equals(type)) {
                String code = Msg.field(json, "code");
                GameRoom target = server.findRoom(code);
                if (target == null) {
                    sendRaw("{\"type\":\"joinError\",\"msg\":\"找不到此房間代碼，請確認後再試一次\"}");
                    return;
                }
                int freeSeat = target.findFreeSeat();
                if (freeSeat < 0) {
                    sendRaw("{\"type\":\"joinError\",\"msg\":\"此房間已滿（最多 "
                            + GameRoom.MAX_PLAYERS + " 人）\"}");
                    return;
                }
                assignRoom(target, name);
            }
            return;
        }
        room.onMessage(seat, json);
    }

    private void assignRoom(GameRoom targetRoom, String name) {
        int freeSeat = targetRoom.findFreeSeat();
        if (freeSeat < 0) {
            sendRaw("{\"type\":\"joinError\",\"msg\":\"此房間已滿（最多 "
                    + GameRoom.MAX_PLAYERS + " 人）\"}");
            return;
        }
        this.room = targetRoom;
        this.seat = freeSeat;
        room.onConnect(seat, name == null ? "" : name, writer, this);
    }

    private void sendRaw(String msg) {
        if (writer != null) {
            writer.println(msg);
            writer.flush();
        }
    }

    public void close() {
        running = false;
        try { socket.close(); } catch (IOException ignored) {}
    }

    private static class WsWriter extends OutputStream {
        private final OutputStream raw;
        private final ByteArrayOutputStream buf = new ByteArrayOutputStream();

        WsWriter(OutputStream raw) { this.raw = raw; }

        @Override
        public void write(int b) { buf.write(b); }

        @Override
        public void write(byte[] b, int off, int len) { buf.write(b, off, len); }

        @Override
        public void flush() throws IOException {
            if (buf.size() > 0) {
                byte[] data = buf.toByteArray();
                int len = data.length;
                while (len > 0 && (data[len-1] == '\n' || data[len-1] == '\r')) len--;
                if (len > 0) {
                    WsFrame.writeText(raw, new String(data, 0, len,
                            java.nio.charset.StandardCharsets.UTF_8));
                }
                buf.reset();
            }
        }
    }
}
