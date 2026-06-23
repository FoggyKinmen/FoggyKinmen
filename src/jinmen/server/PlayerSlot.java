package jinmen.server;

import java.io.PrintWriter;

public class PlayerSlot {

    private final int seat;
    private String name;
    private PrintWriter writer;
    private boolean host;

    public PlayerSlot(int seat) {
        this.seat = seat;
        this.name = "玩家 " + seat;
    }

    public int         seat()        { return seat; }
    public String      name()        { return name; }
    public boolean     isConnected() { return writer != null; }
    public boolean     isHost()      { return host; }
    public PrintWriter writer()      { return writer; }

    public void setHost(boolean h)   { this.host = h; }

    public void connect(String name, PrintWriter writer) {
        this.name   = name;
        this.writer = writer;
    }

    public void disconnect() {
        this.writer = null;
        this.host   = false;
    }

    public void send(String msg) {
        if (writer != null) {
            writer.println(msg);
            writer.flush();
        }
    }
}
