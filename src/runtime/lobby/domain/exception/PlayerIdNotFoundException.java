package runtime.lobby.domain.exception;

public class PlayerIdNotFoundException extends LobbyException {
    public PlayerIdNotFoundException() {super("INVALID_REQUEST", "Player Id was not found");
    }
}
