package jinmen.model;

public class WinResult {

    public enum State { ONGOING, ROC_WIN, CCP_WIN }

    private final State  state;
    private final String reason;

    public WinResult(State state, String reason) {
        this.state  = state;
        this.reason = reason;
    }

    public static WinResult ongoing()              { return new WinResult(State.ONGOING, ""); }
    public static WinResult rocWin(String reason)  { return new WinResult(State.ROC_WIN, reason); }
    public static WinResult ccpWin(String reason)  { return new WinResult(State.CCP_WIN, reason); }

    public State   getState()    { return state; }
    public String  getReason()   { return reason; }
    public boolean isOver()      { return state != State.ONGOING; }
    public boolean isRocWin()    { return state == State.ROC_WIN; }
}
