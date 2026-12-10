package runtime.lobby.domain.exception;

public class AlreadyInLobbyException extends LobbyException {
    public AlreadyInLobbyException() {
        super("ALREADY_IN_LOBBY", "Already in lobby");
    }
}
