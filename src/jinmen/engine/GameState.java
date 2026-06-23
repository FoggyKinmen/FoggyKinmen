package jinmen.engine;

import jinmen.model.ResourcePool;
import jinmen.model.WinResult;

public class GameState {

    public enum Phase { NIGHT, DAY }

    //round
    private int   round  = 1;
    private Phase phase  = Phase.NIGHT;

    //subsystem
    private final ResourcePool        resources   = new ResourcePool();
    private final PlayerRoster        roster      = new PlayerRoster();
    private final NightFlowController nightFlow   = new NightFlowController();
    private final CannonSystem        cannon      = new CannonSystem();
    private final jinmen.event.EventLog log        = new jinmen.event.EventLog();

    //sepcial flags
    private boolean martialLawActive  = false;  //戒嚴 available for this night
    private WinResult latestWinResult = WinResult.ongoing();


    public int                         getRound()      { return round; }
    public Phase                       getPhase()      { return phase; }
    public ResourcePool                getResources()  { return resources; }
    public PlayerRoster                getRoster()     { return roster; }
    public NightFlowController         getNightFlow()  { return nightFlow; }
    public CannonSystem                getCannon()     { return cannon; }
    public jinmen.event.EventLog       getLog()        { return log; }
    public boolean                     isMartialLaw()  { return martialLawActive; }
    public WinResult                   getWinResult()  { return latestWinResult; }

    void setRound(int r)                     { this.round = r; }
    void setPhase(Phase p)                   { this.phase = p; }
    void setMartialLaw(boolean v)            { this.martialLawActive = v; }
    void setLatestWinResult(WinResult wr)    { this.latestWinResult = wr; }

    public void reset() {
        round  = 1;
        phase  = Phase.NIGHT;
        martialLawActive = false;
        latestWinResult  = WinResult.ongoing();
        resources.reset();
        roster.reset();
        nightFlow.reset();
        cannon.resetImmunity();
        log.clear();
    }
}
