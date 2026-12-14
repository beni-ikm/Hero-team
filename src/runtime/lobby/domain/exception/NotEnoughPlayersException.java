package runtime.lobby.domain.exception;

public class NotEnoughPlayersException extends LobbyException {

    private static final String CODE = "NOT_ENOUGH_PLAYERS";

    public NotEnoughPlayersException(int minimum) {
        super(CODE, "There is not enough players to start the game - Minimum : "+ minimum);
    }
}
