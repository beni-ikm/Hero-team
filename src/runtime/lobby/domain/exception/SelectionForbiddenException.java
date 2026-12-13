package runtime.lobby.domain.exception;

public class SelectionForbiddenException extends HeroSelectionException {
    public SelectionForbiddenException() {
        super("FORBIDDEN", "You can only choose your own heroes, and only for yourself.");
    }
}
