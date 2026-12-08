package runtime.lobby.domain.exception;

public class PlayersNotReadyException extends LobbyException {
    public PlayersNotReadyException() {
        super("PLAYERS_NOT_READY", "Every member of the lobby must select a hero before the game starts");
    }
}
