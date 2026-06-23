package jinmen.event;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class GameEvent {

    public enum Type { INFO, ACTION, CANNON, VOTE, ELIMINATE, WIN }

    private final int    round;
    private final Type   type;
    private final String message;
    private final String timestamp;

    public GameEvent(int round, Type type, String message) {
        this.round     = round;
        this.type      = type;
        this.message   = message;
        this.timestamp = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }

    public int    getRound()    { return round; }
    public Type   getType()     { return type; }
    public String getMessage()  { return message; }
    public String getTimestamp(){ return timestamp; }

    @Override
    public String toString() {
        return String.format("[R%d %s][%-10s] %s", round, timestamp, type, message);
    }
}
