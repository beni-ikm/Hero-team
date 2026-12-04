package runtime.session.domain.exception;

public class InvalidSessionTokenException extends SessionException {
    public InvalidSessionTokenException() {
        super("Session token is invalid");
    }
}
