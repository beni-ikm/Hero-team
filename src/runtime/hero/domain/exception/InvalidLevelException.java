package runtime.hero.domain.exception;

public class InvalidLevelException extends RuntimeException {
    public InvalidLevelException() {
        super("Level must be between 1 and 5.");
    }
}
