package jinmen.event;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class EventLog {

    private final List<GameEvent> events = new ArrayList<>();

    public synchronized void add(GameEvent e) {
        events.add(e);
    }

    public synchronized List<GameEvent> getAll() {
        return Collections.unmodifiableList(new ArrayList<>(events));
    }

    public synchronized List<GameEvent> getLatest(int n) {
        int size = events.size();
        int from = Math.max(0, size - n);
        List<GameEvent> sub = new ArrayList<>(events.subList(from, size));
        Collections.reverse(sub);
        return Collections.unmodifiableList(sub);
    }

    public synchronized void clear() { events.clear(); }

    public synchronized int size() { return events.size(); }
}
