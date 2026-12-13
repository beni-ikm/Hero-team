package runtime.hero.application.port;

public record UseItemResult(
        String heroId,
        String itemId,
        int healedAmount,
        int currentHp,
        int maxHp
) {}