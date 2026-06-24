package jinmen.model;

public enum Role {

    //金門陣營
    SOLDIER(Team.ROC, "守軍/居民",
            "無特殊能力，依靠觀察與討論。",
            6),

    INTELLIGENCE(Team.ROC, "情報官",
            "每晚查驗1人。若目標當晚有執行任何行動, 回應有行動, 否則回應無行動, 不可連續驗同一人",
            1),

    PATROL(Team.ROC, "巡邏隊長",
            "每場可發動2次, 夜晚宣布封鎖一名玩家, 當晚所有能力癱瘓, 只要1名滲透者被封鎖, 共匪當晚無法行動, 不可連續封鎖同一人",
            1),

    ENGINEER(Team.ROC, "工兵隊長",
            "每場可發動2次, 宣告防禦加強: [1]緊急修復(任一資源+1) 或 [2]防禦砲擊(當晚免疫砲擊)",
            1),

    //共匪陣營
    INFILTRATOR(Team.CCP, "滲透者",
            "每晚共同討論並執行一項破壞: 糧食-1/民心-1/防禦-1/暗殺(整局限1次, 使指定玩家出局)",
            2),

    RADIO(Team.CCP, "地下電台",
            "每晚可發動心理戰廣播使民心-1, 第1次必定成功; 第2次起成功率50%(骰1-3成功), 失敗後重置連續計數",
            1);

    private final Team   team;
    private final String displayName;
    private final String abilityDesc;
    private final int    defaultCount;

    Role(Team team, String displayName, String abilityDesc, int defaultCount) {
        this.team         = team;
        this.displayName  = displayName;
        this.abilityDesc  = abilityDesc;
        this.defaultCount = defaultCount;
    }

    public Team   getTeam()        { return team; }
    public String getDisplayName() { return displayName; }
    public String getAbilityDesc() { return abilityDesc; }
    public int    getDefaultCount(){ return defaultCount; }
}
