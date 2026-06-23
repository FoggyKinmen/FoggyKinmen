package jinmen.model;

public enum NightPhase {

    PATROL_ACTION    (1, "巡邏隊長宣告",
            "若使用能力, 封鎖指定玩家(當晚所有能力癱瘓), 只要1名滲透者被封鎖, 共匪當晚無法行動"),

    ENGINEER_ACTION  (2, "工兵隊長宣告",
            "若使用能力, 選擇：[1]緊急修復(任一資源+1)或 [2]防禦砲擊(當晚免疫砲擊)"),

    INFILTRATOR_ACTION(3, "滲透者行動",
            "共同手勢執行一項: 糧食-1 / 民心-1 / 防禦-1 / 暗殺(整局限1次)"),

    RADIO_ACTION     (4, "地下電台廣播",
            "示意是否發動廣播(民心-1) 第1次必成; 第2次起骰1-3成功, 失敗重置"),

    INTELLIGENCE_ACTION(5, "情報官查驗",
            "指向1人, 教師回應: 有行動 / 無行動, 不可連續驗同一人"),

    CANNON_EVENT     (6, "砲擊事件",
            "擲骰, 奇回合骰1-3觸發; 偶回合必定觸發, 1-2: 糧食-1, 3-4: 防禦-1, 5-6:民心-1");

    private final int    order;
    private final String displayName;
    private final String instruction;

    NightPhase(int order, String displayName, String instruction) {
        this.order       = order;
        this.displayName = displayName;
        this.instruction = instruction;
    }

    public int    getOrder()       { return order; }
    public String getDisplayName() { return displayName; }
    public String getInstruction() { return instruction; }

    public NightPhase next() {
        NightPhase[] all = values();
        int idx = this.ordinal() + 1;
        return idx < all.length ? all[idx] : null;
    }
}
