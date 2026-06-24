package jinmen.server;

import jinmen.engine.*;
import jinmen.model.*;
import jinmen.ui.ConsoleOutput;

import java.io.PrintWriter;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class GameRoom {

    public static final int MAX_PLAYERS = 12;

    private static final Set<String> HOST_ONLY_CMDS = Set.of(
            "n", "c", "s", "es", "day", "next", "reset", "r", "v", "win", "e", "t", "transferHost"
    );

    private final String           code;
    private final GameEngine       engine  = new GameEngine();
    private final List<PlayerSlot> slots   = new CopyOnWriteArrayList<>();
    private final GameStateSerializer ser  = new GameStateSerializer();
    private final ConsoleOutput    console;
    private final Map<Integer, ClientHandler> handlers = new ConcurrentHashMap<>();

    private int hostSeat = 0;

    public GameRoom(String code, ConsoleOutput console) {
        this.code    = code;
        this.console = console;
        for (int i = 1; i <= MAX_PLAYERS; i++) slots.add(new PlayerSlot(i));
        engine.reset();
    }

    public String code() { return code; }

    public synchronized boolean isEmpty() {
        for (PlayerSlot s : slots) if (s.isConnected()) return false;
        return true;
    }

    public int findFreeSeat() {
        for (PlayerSlot s : slots) {
            if (!s.isConnected()) return s.seat();
        }
        return -1;
    }

    public synchronized void onConnect(int seat, String name, PrintWriter writer, ClientHandler handler) {
        handlers.put(seat, handler);
        PlayerSlot s = slot(seat);
        s.connect(name.isBlank() ? ("玩家 " + seat) : name, writer);

        boolean isFirstHost = (hostSeat == 0);
        if (isFirstHost) {
            hostSeat = seat;
            s.setHost(true);
            console.log("[房間 " + code + "] 連線：座位 " + seat + " 已連入（自動成為主持人）");
        } else {
            console.log("[房間 " + code + "] 連線：座位 " + seat + " 已連入");
        }

        s.send("{\"type\":\"welcome\",\"seat\":" + seat
                + ",\"name\":" + Msg.q(s.name())
                + ",\"host\":" + isFirstHost
                + ",\"hostSeat\":" + hostSeat
                + ",\"code\":" + Msg.q(code) + "}");
        s.send(serializeState());
        broadcastPlayerList();
    }

    public synchronized void onDisconnect(int seat) {
        handlers.remove(seat);
        slot(seat).disconnect();
        console.log("[房間 " + code + "] 斷線：座位 " + seat
                + (seat == hostSeat ? "（主持人離線，轉移中…）" : ""));

        if (seat == hostSeat) {
            hostSeat = 0;
            for (PlayerSlot s : slots) {
                if (s.isConnected()) {
                    hostSeat = s.seat();
                    s.setHost(true);
                    console.log("[房間 " + code + "] 主持人已轉移至座位 " + hostSeat);
                    s.send("{\"type\":\"hostTransfer\",\"hostSeat\":" + hostSeat + "}");
                    break;
                }
            }
        }
        broadcastPlayerList();
    }

    public synchronized void onMessage(int seat, String json) {
        String type = Msg.field(json, "type");
        console.log("[房間 " + code + "][R" + engine.getState().getRound() + "] 座位" + seat + " → " + json);

        switch (type) {
            case Msg.C_JOIN -> {
                String name = Msg.field(json, "name");
                if (!name.isBlank()) {
                    slot(seat).connect(name, slot(seat).writer());
                    broadcastPlayerList();
                }
            }
            case Msg.C_CMD -> {
                String cmd = Msg.field(json, "cmd");
                handleGameCommand(seat, cmd, json);
            }
            case Msg.C_CHAT -> {
                String text = Msg.field(json, "text");
                String from = slot(seat).name();
                broadcastAll("{\"type\":\"chat\",\"from\":" + Msg.q(from)
                        + ",\"text\":" + Msg.q(text) + "}");
            }
        }
    }

    private void handleGameCommand(int seat, String cmd, String json) {
        if (HOST_ONLY_CMDS.contains(cmd) && seat != hostSeat) {
            slot(seat).send("{\"type\":\"error\",\"msg\":\"只有主持人可以執行此操作\"}");
            console.log("  [拒絕] [房間 " + code + "] 座位 " + seat + " 嘗試執行主持人指令 " + cmd);
            return;
        }
        if (!HOST_ONLY_CMDS.contains(cmd)) {
            slot(seat).send("{\"type\":\"error\",\"msg\":\"未知指令：" + cmd + "\"}");
            return;
        }
        if (cmd.equals("transferHost")) {
            handleTransferHost(json);
            return;
        }

        String result;
        try {
            result = dispatchCommand(cmd, json);
        } catch (Exception e) {
            slot(seat).send("{\"type\":\"error\",\"msg\":" + Msg.q("指令錯誤：" + e.getMessage()) + "}");
            return;
        }

        broadcastState();

        WinResult wr = engine.getState().getWinResult();
        if (wr.isOver()) {
            broadcastAll("{\"type\":\"win\",\"roc\":" + wr.isRocWin()
                    + ",\"reason\":" + Msg.q(wr.getReason()) + "}");
        }

        if (result != null) console.log("執行：" + result);
    }

    private void handleTransferHost(String json) {
        int targetSeat;
        try {
            targetSeat = Integer.parseInt(Msg.field(json, "seat"));
        } catch (Exception ex) {
            slot(hostSeat).send("{\"type\":\"error\",\"msg\":\"轉移主持人失敗：座位編號錯誤\"}");
            return;
        }
        if (targetSeat < 1 || targetSeat > MAX_PLAYERS || !slot(targetSeat).isConnected()) {
            slot(hostSeat).send("{\"type\":\"error\",\"msg\":\"轉移主持人失敗：該座位未連線\"}");
            return;
        }
        if (targetSeat == hostSeat) return;

        slot(hostSeat).setHost(false);
        hostSeat = targetSeat;
        slot(hostSeat).setHost(true);
        console.log("[房間 " + code + "] 主持人手動轉移至座位 " + hostSeat);
        broadcastAll("{\"type\":\"hostTransfer\",\"hostSeat\":" + hostSeat + "}");
        broadcastPlayerList();
    }

    private String dispatchCommand(String cmd, String json) {
        GameEngine e = engine;
        return switch (cmd) {
            case "n"     -> { e.advanceNightStep();  yield "推進夜間步驟"; }
            case "c"     -> { var r = e.fireCannon(); yield r.describe(); }
            case "s"     -> { e.engineerShield();    yield "工兵防禦保護"; }
            case "day"   -> { e.enterDay();           yield "進入白天"; }
            case "next"  -> { var wr = e.nextRound(); yield "回合推進"; }
            case "reset" -> { e.reset();              yield "遊戲重置"; }
            case "win"   -> { var w = e.checkWinNow(); yield w.getReason().isBlank() ? "尚未分出勝負" : w.getReason(); }
            case "r" -> {
                String res = Msg.field(json, "res");
                int delta  = Integer.parseInt(Msg.field(json, "delta"));
                ResourceType rt = switch (res) {
                    case "food"    -> ResourceType.FOOD;
                    case "moral"   -> ResourceType.MORAL;
                    case "defense" -> ResourceType.DEFENSE;
                    default -> throw new IllegalArgumentException("unknown resource: " + res);
                };
                e.adjResource(rt, delta, "手動調整");
                yield "資源調整：" + res + " " + (delta > 0 ? "+" : "") + delta;
            }
            case "v" -> {
                int id          = Integer.parseInt(Msg.field(json, "id"));
                boolean exCcp   = Boolean.parseBoolean(Msg.field(json, "exileCcp"));
                boolean tied    = Boolean.parseBoolean(Msg.field(json, "tied"));
                boolean portHit = Boolean.parseBoolean(Msg.field(json, "portHit"));
                yield e.executeDayAction(DayAction.fromId(id), exCcp, tied, portHit);
            }
            case "e" -> {
                int pid = Integer.parseInt(Msg.field(json, "pid"));
                e.getState().getRoster().findById(pid).ifPresent(p -> {
                    if (p.isEliminated()) e.revivePlayer(pid);
                    else e.eliminatePlayer(pid);
                });
                yield "玩家 " + pid + " 狀態切換";
            }
            case "t" -> {
                int pid = Integer.parseInt(Msg.field(json, "pid"));
                e.toggleSuspect(pid);
                yield "玩家 " + pid + " 嫌疑標記";
            }
            case "es" -> {
                String res = Msg.field(json, "res");
                ResourceType rt = switch (res) {
                    case "food"  -> ResourceType.FOOD;
                    case "moral" -> ResourceType.MORAL;
                    default      -> ResourceType.DEFENSE;
                };
                e.engineerRepair(rt);
                yield "工兵緊急修復：" + res;
            }
            default -> throw new IllegalArgumentException("unknown cmd: " + cmd);
        };
    }

    //bcast
    public void broadcastState() {
        String msg = serializeState();
        for (PlayerSlot s : slots) s.send(msg);
    }

    public void broadcastAll(String msg) {
        for (PlayerSlot s : slots) s.send(msg);
    }

    public void broadcastPlayerList() {
        StringBuilder sb = new StringBuilder("{\"type\":\"playerList\",\"hostSeat\":")
                .append(hostSeat).append(",\"players\":[");
        for (int i = 0; i < slots.size(); i++) {
            PlayerSlot s = slots.get(i);
            if (i > 0) sb.append(",");
            sb.append("{\"seat\":").append(s.seat());
            sb.append(",\"name\":").append(Msg.q(s.name()));
            sb.append(",\"connected\":").append(s.isConnected());
            sb.append(",\"host\":").append(s.isHost());
            sb.append("}");
        }
        sb.append("]}");
        broadcastAll(sb.toString());
    }

    private String serializeState() {
        String base = ser.serialize(engine.getState(), slots);
        return base.substring(0, base.length() - 1)
                + ",\"hostSeat\":" + hostSeat + "}";
    }

    private PlayerSlot slot(int seat) { return slots.get(seat - 1); }
}
