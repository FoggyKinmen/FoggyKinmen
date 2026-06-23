package jinmen.server;

import jinmen.ui.ConsoleOutput;

import java.security.SecureRandom;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class RoomManager {

    private static final int CODE_MIN = 100000;
    private static final int CODE_MAX = 999999;

    private final Map<String, GameRoom> rooms = new ConcurrentHashMap<>();
    private final SecureRandom random = new SecureRandom();
    private final ConsoleOutput console;

    public RoomManager(ConsoleOutput console) {
        this.console = console;
    }

    public synchronized GameRoom createRoom() {
        String code = generateUniqueCode();
        GameRoom room = new GameRoom(code, console);
        rooms.put(code, room);
        console.log("房間建立：" + code + "(目前進行中房間數: " + rooms.size() + ")");
        return room;
    }

    public GameRoom find(String code) {
        if (code == null) return null;
        return rooms.get(code.trim());
    }

    public synchronized void reapIfEmpty(GameRoom room) {
        if (room != null && room.isEmpty()) {
            rooms.remove(room.code(), room);
            console.log("房間已關閉(無玩家): " + room.code() + "(目前進行中房間數: " + rooms.size() + ")");
        }
    }

    public int activeRoomCount() { return rooms.size(); }

    private String generateUniqueCode() {
        String code;
        do {
            int n = CODE_MIN + random.nextInt(CODE_MAX - CODE_MIN + 1);
            code = Integer.toString(n);
        } while (rooms.containsKey(code));
        return code;
    }
}
