package runtime.lobby.domain.exception;

public class NotHostException extends LobbyException {
    public NotHostException() {
        super("NOT_HOST", "Only the host of the lobby can start the game");
    }
}
