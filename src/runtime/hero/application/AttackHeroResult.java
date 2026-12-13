package runtime.hero.application;

public record AttackHeroResult(
        String attackerId,
        String targetId,
        int roll,
        int attackTotal,
        int targetArmorClass,
        String outcome, // HIT, MISS, CRITICAL_HIT, CRITICAL_MISS
        int damage,
        HitPointsOutput targetHitPoints,
        boolean targetDefeated,
        int experienceGained,
        ItemSummaryOutput itemGained,
        String gameState // IN_PROGRESS, FINISHED
) {
    public record HitPointsOutput(int current, int max) {}
    public record ItemSummaryOutput(String id, String name) {}
}