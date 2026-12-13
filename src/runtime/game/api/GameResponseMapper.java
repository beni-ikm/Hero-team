package runtime.game.api;

import runtime.game.api.dto.GameResponse;
import runtime.game.application.GameOutput;

public class GameResponseMapper {

    public GameResponse toResponse(GameOutput game) {
        return new GameResponse(
                game.id(),
                game.lobbyId(),
                game.heroes().stream()
                        .map(hero -> new GameResponse.Hero(hero.heroId(), hero.playerId()))
                        .toList());
    }
}
