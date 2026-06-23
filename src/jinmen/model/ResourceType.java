package jinmen.model;

public enum ResourceType {
    FOOD("糧食", "補給崩潰"),
    MORAL("民心", "居民失控與恐慌蔓延"),
    DEFENSE("防禦", "防線失守");

    private final String displayName;
    private final String depletionMessage;

    ResourceType(String displayName, String depletionMessage) {
        this.displayName = displayName;
        this.depletionMessage = depletionMessage;
    }

    public String getDisplayName()     { return displayName; }
    public String getDepletionMessage(){ return depletionMessage; }
}
