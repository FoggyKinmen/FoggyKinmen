package jinmen.engine;

import java.util.Random;

public class Dice {

    private final Random rng;
    private int lastRoll = 0;

    public Dice() { this.rng = new Random(); }
    public Dice(long seed) { this.rng = new Random(seed); }

    public int roll() {
        lastRoll = rng.nextInt(6) + 1;
        return lastRoll;
    }

    public int getLastRoll() { return lastRoll; }

    public static boolean isCannonTriggered(int roll, int round) {
        if (round % 2 == 0) return true;
        return roll <= 3;
    }

    public static jinmen.model.ResourceType getCannonTarget(int roll) {
        return switch (roll) {
            case 1, 2 -> jinmen.model.ResourceType.FOOD;
            case 3, 4 -> jinmen.model.ResourceType.DEFENSE;
            default   -> jinmen.model.ResourceType.MORAL;
        };
    }
}