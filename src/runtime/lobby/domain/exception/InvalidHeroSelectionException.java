package runtime.lobby.domain.exception;

public class InvalidHeroSelectionException extends HeroSelectionException {
    public InvalidHeroSelectionException() {
        super("INVALID_REQUEST", "The heroId field is required.");
    }
}
