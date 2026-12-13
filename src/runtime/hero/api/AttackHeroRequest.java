package runtime.hero.api;

public record AttackHeroRequest(
        String attackerPlayerId,
        String attackerHeroId,
        String targetHeroId
) {}