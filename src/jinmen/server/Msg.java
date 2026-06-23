package jinmen.server;

import java.io.Serializable;
import java.util.Map;

public final class Msg {

    public static final String T_WELCOME     = "welcome";
    public static final String T_STATE       = "state";
    public static final String T_EVENT       = "event";
    public static final String T_CHAT        = "chat";
    public static final String T_WIN         = "win";
    public static final String T_ERROR       = "error";
    public static final String T_PLAYER_LIST = "playerList";
    public static final String T_JOIN_ERROR  = "joinError";

    public static final String C_JOIN        = "join";
    public static final String C_CMD         = "cmd";
    public static final String C_CHAT        = "chat";
    public static final String C_HOST_ROOM   = "host";
    public static final String C_JOIN_ROOM   = "joinRoom";

    private Msg() {}

    public static String build(String type, String... kvPairs) {
        StringBuilder sb = new StringBuilder("{\"type\":\"").append(type).append("\"");
        for (int i = 0; i + 1 < kvPairs.length; i += 2) {
            sb.append(",\"").append(kvPairs[i]).append("\":").append(kvPairs[i + 1]);
        }
        sb.append("}");
        return sb.toString();
    }

    public static String q(String s) {
        if (s == null) return "null";
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"")
                       .replace("\n", "\\n").replace("\r", "\\r") + "\"";
    }

    public static String field(String json, String key) {
        String token = "\"" + key + "\":";
        int idx = json.indexOf(token);
        if (idx < 0) return "";
        int start = idx + token.length();
        if (json.charAt(start) == '"') {
            int end = json.indexOf('"', start + 1);
            return json.substring(start + 1, end);
        } else {
            int end = json.indexOf(',', start);
            if (end < 0) end = json.indexOf('}', start);
            return json.substring(start, end).trim();
        }
    }
}
