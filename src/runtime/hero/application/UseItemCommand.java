package runtime.hero.application;

public record UseItemCommand(String playerId, String heroId, String itemId) {}