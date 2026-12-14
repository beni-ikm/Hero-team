package runtime.lobby.domain.exception;

public class LobbyClosedException extends LobbyException {
    public LobbyClosedException() {super("LOBBY_CLOSED", "The lobby is closed");
    }
}
