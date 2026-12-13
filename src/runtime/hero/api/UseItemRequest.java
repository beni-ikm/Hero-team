package runtime.hero.api;

public record UseItemRequest(
        String playerId,
        String heroId,
        String itemId
) {}