package jinmen.server;

import jinmen.engine.GameState;
import jinmen.model.*;

public class GameStateSerializer {

    public String serialize(GameState state, java.util.List<PlayerSlot> slots) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"type\":\"state\"");

        sb.append(",\"round\":").append(state.getRound());
        sb.append(",\"phase\":").append(Msg.q(state.getPhase().name()));

        ResourcePool r = state.getResources();
        sb.append(",\"res\":{");
        sb.append("\"food\":").append(r.get(ResourceType.FOOD));
        sb.append(",\"moral\":").append(r.get(ResourceType.MORAL));
        sb.append(",\"defense\":").append(r.get(ResourceType.DEFENSE));
        sb.append("}");

        NightPhase np = state.getNightFlow().current();
        sb.append(",\"nightStep\":").append(np == null ? -1 : np.getOrder());

        sb.append(",\"players\":[");
        java.util.List<jinmen.model.Player> players = state.getRoster().getAll();
        for (int i = 0; i < players.size(); i++) {
            jinmen.model.Player p = players.get(i);
            if (i > 0) sb.append(",");
            sb.append("{\"id\":").append(p.getId());
            sb.append(",\"name\":").append(Msg.q(p.getName()));
            sb.append(",\"role\":").append(Msg.q(p.getRole().getDisplayName()));
            sb.append(",\"team\":").append(Msg.q(p.getTeam().name()));
            sb.append(",\"elim\":").append(p.isEliminated());
            sb.append(",\"suspect\":").append(p.isSuspected());
            sb.append("}");
        }
        sb.append("]");

        sb.append(",\"slots\":[");
        for (int i = 0; i < slots.size(); i++) {
            PlayerSlot s = slots.get(i);
            if (i > 0) sb.append(",");
            sb.append("{\"seat\":").append(s.seat());
            sb.append(",\"name\":").append(Msg.q(s.name()));
            sb.append(",\"connected\":").append(s.isConnected());
            sb.append("}");
        }
        sb.append("]");

        WinResult wr = state.getWinResult();
        sb.append(",\"winOver\":").append(wr.isOver());
        if (wr.isOver()) {
            sb.append(",\"winRoc\":").append(wr.isRocWin());
            sb.append(",\"winReason\":").append(Msg.q(wr.getReason()));
        }

        sb.append(",\"log\":[");
        java.util.List<jinmen.event.GameEvent> events = state.getLog().getLatest(10);
        for (int i = 0; i < events.size(); i++) {
            jinmen.event.GameEvent e = events.get(i);
            if (i > 0) sb.append(",");
            sb.append("{\"round\":").append(e.getRound());
            sb.append(",\"type\":").append(Msg.q(e.getType().name()));
            sb.append(",\"msg\":").append(Msg.q(e.getMessage()));
            sb.append("}");
        }
        sb.append("]");

        sb.append("}");
        return sb.toString();
    }
}
