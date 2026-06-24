package jinmen.model;

import java.util.EnumMap;
import java.util.Map;

/**
 * default 6, max 10, min 0
 */
public class ResourcePool {

    public static final int INITIAL = 6;
    public static final int MAX     = 10;
    public static final int MIN     = 0;

    private final EnumMap<ResourceType, Integer> values = new EnumMap<>(ResourceType.class);

    public ResourcePool() {
        reset();
    }


    public void reset() {
        for (ResourceType rt : ResourceType.values()) {
            values.put(rt, INITIAL);
        }
    }

    public int get(ResourceType rt) {
        return values.get(rt);
    }

    public int adjust(ResourceType rt, int delta) {
        int before = values.get(rt);
        int after  = Math.max(MIN, Math.min(MAX, before + delta));
        values.put(rt, after);
        return after - before;          // 實際變動
    }

    public boolean anyDepleted() {
        return values.values().stream().anyMatch(v -> v <= 0);
    }

    public ResourceType getFirstDepleted() {
        for (ResourceType rt : ResourceType.values()) {
            if (values.get(rt) <= 0) return rt;
        }
        return null;
    }

    public int total() {
        return values.values().stream().mapToInt(Integer::intValue).sum();
    }

    public boolean allAboveZero() {
        return values.values().stream().allMatch(v -> v > 0);
    }

    @Override
    public String toString() {
        return String.format("糧食=%d  民心=%d  防禦=%d  (總和=%d)",
                values.get(ResourceType.FOOD),
                values.get(ResourceType.MORAL),
                values.get(ResourceType.DEFENSE),
                total());
    }
}
