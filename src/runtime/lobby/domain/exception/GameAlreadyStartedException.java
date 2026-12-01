package runtime.lobby.domain.exception;

public class GameAlreadyStartedException extends LobbyException {
    public GameAlreadyStartedException() {
        super("GAME_ALREADY_STARTED", "The game of this lobby has already started");
    }
}
