package runtime.game.domain.exception;

public class NotInGameException extends GameException {
    public NotInGameException() {
        super("FORBIDDEN", "Only players with a hero in this game can see it");
    }
}
