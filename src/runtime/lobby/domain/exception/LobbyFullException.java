package runtime.lobby.domain.exception;

public class LobbyFullException extends LobbyException {
    public LobbyFullException() {super("LOBBY_FULL", "The lobby you tried to join is already full");
    }
}
