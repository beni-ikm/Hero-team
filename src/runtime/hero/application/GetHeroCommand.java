package runtime.hero.application;

public record GetHeroCommand(
        String playerId,
        String heroId) {
}
