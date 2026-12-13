package runtime.hero.application;

public record AttackHeroCommand(String playerId, String attackerHeroId, String targetHeroId) {}