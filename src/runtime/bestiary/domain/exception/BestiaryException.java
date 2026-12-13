package runtime.bestiary.domain.exception;

public abstract class BestiaryException extends RuntimeException {
    protected BestiaryException(String message) {
        super(message);
    }

    protected BestiaryException(String message, Throwable cause) {
        super(message, cause);
    }
}
