package runtime.hero.domain;

public final class LevelingPolicy {
    private static final int[] THRESHOLDS = { 0, 300, 900, 2700, 6500 };
    private static final int MAX_LEVEL = 5;

    public LevelingPolicy() {}

    public int targetLevelForXp(int experience) {
        int level = 1;
        for (int i = 2; i <= MAX_LEVEL; i++) {
            if (experience >= THRESHOLDS[i - 1]) {
                level = i;
            }
        }
        return level;
    }
    public int xpForNextLevel(int level) {
        if (level < 1) {
            return THRESHOLDS[1];
        }
        if (level >= MAX_LEVEL) {
            return Integer.MAX_VALUE;
        }
        return THRESHOLDS[level];
    }
}