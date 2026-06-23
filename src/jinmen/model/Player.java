package jinmen.model;

public class Player {

    private final int    id;
    private       String name;
    private       Role   role;
    private       boolean eliminated = false;
    private       boolean suspected  = false;

    public Player(int id, String name, Role role) {
        this.id   = id;
        this.name = name;
        this.role = role;
    }

    //status
    public void eliminate()  { eliminated = true; }
    public void revive()     { eliminated = false; }
    public void setSuspected(boolean v) { suspected = v; }
    public void toggleSuspected()       { suspected = !suspected; }

    public int     getId()          { return id; }
    public String  getName()        { return name; }
    public Role    getRole()        { return role; }
    public Team    getTeam()        { return role.getTeam(); }
    public boolean isEliminated()   { return eliminated; }
    public boolean isSuspected()    { return suspected; }
    public boolean isAlive()        { return !eliminated; }

    @Override
    public String toString() {
        String status = eliminated ? "[出局]" : suspected ? "[嫌疑]" : "[存活]";
        return String.format("P%02d %-6s %-6s %s",
                id, name, role.getDisplayName(), status);
    }
}
