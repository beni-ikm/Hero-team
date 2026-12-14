package runtime.hero.application;

public record UseItemResult(
        String equipmentId,
        int healed,
        HitPoints hitPoints
) {
    public record HitPoints(int current, int max) {}

    public int healedAmount() {
        return healed;
    }
}