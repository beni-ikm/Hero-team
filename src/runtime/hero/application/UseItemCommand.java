package runtime.hero.application.port;

public record UseItemCommand(String playerId, String heroId, String itemId) {}