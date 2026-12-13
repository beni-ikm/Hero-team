package runtime.hero.domain;

public final class LevelingPolicy {
    private static final int[] THRESHOLDS = { 0, 300, 900, 2700, 6500 };
    private static final int MAX_LEVEL = 5;

    private LevelingPolicy() {}

    public static int targetLevelForXp(int experience) {
        int level = 1;
        for (int i = 2; i <= MAX_LEVEL; i++) {
            if (experience >= THRESHOLDS[i - 1]) {
                level = i;
            }
        }
        return level;
    }

    public static int hpGainPerLevel(int baseClassHp, int conModifier) {
        return Math.max(1, (baseClassHp / 2) + conModifier);
    }

    int xpForNextLevel(int level) { return Math.max(1, level) * 100; }
}