package runtime.hero.domain.exception;

public class InvalidLevelException extends HeroException {
    public InvalidLevelException() {
        super("INVALID_REQUEST", "Invalid level.");
    }
}
