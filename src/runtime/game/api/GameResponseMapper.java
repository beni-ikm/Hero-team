package runtime.game.api;

import runtime.game.api.dto.GameResponse;
import runtime.game.application.GameOutput;

public class GameResponseMapper {

    private static final String FREE_FOR_ALL = "FREE_FOR_ALL";
    private static final String NO_WINNER_YET = null;

    public GameResponse toResponse(GameOutput game) {
        return new GameResponse(
                game.id(),
                game.lobbyId(),
                FREE_FOR_ALL,
                game.state(),
                NO_WINNER_YET,
                game.heroes().stream().map(this::toHero).toList());
    }

    private GameResponse.Hero toHero(GameOutput.Hero hero) {
        return new GameResponse.Hero(
                hero.heroId(),
                hero.name(),
                hero.playerId(),
                hero.level(),
                new GameResponse.HitPoints(hero.currentHitPoints(), hero.maxHitPoints()));
    }
}
