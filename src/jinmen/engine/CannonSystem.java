package jinmen.engine;

import jinmen.model.ResourcePool;
import jinmen.model.ResourceType;

public class CannonSystem {

    private final Dice dice;
    private boolean immuneThisNight = false;

    public CannonSystem() { this.dice = new Dice(); }
    public CannonSystem(long seed) { this.dice = new Dice(seed); }

    public void activateImmunity() { immuneThisNight = true; }

    public void resetImmunity() { immuneThisNight = false; }

    public CannonResult resolve(int round, ResourcePool res) {
        int roll      = dice.roll();
        boolean trig  = Dice.isCannonTriggered(roll, round);

        if (!trig) {
            return new CannonResult(roll, false, null, 0, immuneThisNight);
        }
        if (immuneThisNight) {
            return new CannonResult(roll, true, null, 0, true);
        }

        ResourceType target = Dice.getCannonTarget(roll);
        int actual = res.adjust(target, -1);
        return new CannonResult(roll, true, target, actual, false);
    }

    public record CannonResult(
            int          roll,
            boolean      triggered,
            ResourceType target,
            int          resourceDelta,
            boolean      blocked
    ) {
        public String describe() {
            if (!triggered) return String.format("骰出 %d, 未觸發砲擊", roll);
            if (blocked)    return String.format("骰出 %d, 砲擊觸發但被工兵隊長防禦抵消", roll);
            return String.format("砲擊! 骰出 %d，%s %d",
                    roll, target.getDisplayName(), resourceDelta);
        }
    }
}
