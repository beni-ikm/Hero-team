package runtime.lobby.domain.exception;

public class PlayerNotInLobbyException extends HeroSelectionException {
    public PlayerNotInLobbyException() {
        super("PLAYER_NOT_IN_LOBBY", "The player is not a member of this lobby.");
    }
}
