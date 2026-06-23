package jinmen.model;

public enum Team {
    ROC("金門陣營"),
    CCP("共匪陣營");

    private final String displayName;
    Team(String displayName) { this.displayName = displayName; }
    public String getDisplayName() { return displayName; }
}
