package runtime.bestiary.infrastructure;

import runtime.bestiary.domain.exception.BestiaryException;

public class BestiaryLoadingException extends BestiaryException {
    public BestiaryLoadingException(String message) {
        super(message);
    }

    public BestiaryLoadingException(String message, Throwable cause) {
        super(message, cause);
    }
}
