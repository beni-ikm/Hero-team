package runtime.hero.application;

public record UseItemResult(
        String heroId,
        String itemId,
        int healedAmount,
        int currentHp,
        int maxHp
) {}