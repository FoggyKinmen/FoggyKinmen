package jinmen.engine;

import jinmen.model.NightPhase;

public class NightFlowController {

    private NightPhase currentPhase;
    private int completedCount = 0;

    public NightFlowController() {
        reset();
    }

    public void reset() {
        currentPhase   = NightPhase.values()[0];
        completedCount = 0;
    }

    public NightPhase current() { return currentPhase; }

    public boolean isComplete() { return currentPhase == null; }

    public int completedCount() { return completedCount; }

    public NightPhase advance() {
        if (currentPhase == null) return null;
        completedCount++;
        currentPhase = currentPhase.next();
        return currentPhase;
    }

    public void jumpTo(NightPhase phase) {
        currentPhase = phase;
    }
}
