package jinmen.model;

public enum DayAction {

    BUILD_TUNNEL      (1, "修築坑道",   "防禦+1，糧食-1"),
    DISTRIBUTE_FOOD   (2, "發放糧食",   "民心+1，糧食-1"),
    INTELLIGENCE_CHECK(3, "情報清查",   "放逐共匪→民心+1+額外資源+1；放逐金門→民心-1（平票需再投一次）"),
    MARTIAL_LAW       (4, "實施戒嚴",   "癱瘓電台廣播與暗殺，但糧食-1、防禦-1"),
    REPAIR_PORT       (5, "搶修港口",   "糧食+1（若當晚觸發砲擊，額外防禦-1）"),
    HOLD              (6, "保持現狀",   "無效果");

    private final int    id;
    private final String displayName;
    private final String effectDesc;

    DayAction(int id, String displayName, String effectDesc) {
        this.id          = id;
        this.displayName = displayName;
        this.effectDesc  = effectDesc;
    }

    public int    getId()          { return id; }
    public String getDisplayName() { return displayName; }
    public String getEffectDesc()  { return effectDesc; }

    public static DayAction fromId(int id) {
        for (DayAction a : values()) {
            if (a.id == id) return a;
        }
        throw new IllegalArgumentException("無效的行動 ID: " + id);
    }
}
