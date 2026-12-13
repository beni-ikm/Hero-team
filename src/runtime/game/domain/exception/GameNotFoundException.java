package runtime.game.domain.exception;

import runtime.game.domain.GameId;

public class GameNotFoundException extends GameException {
    public GameNotFoundException(GameId id) {
        super("GAME_NOT_FOUND", "Game with id " + id.value() + " was not found");
    }
}
