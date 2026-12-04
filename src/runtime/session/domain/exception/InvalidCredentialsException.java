package runtime.session.domain.exception;

public class InvalidCredentialsException extends SessionException {
    public InvalidCredentialsException() {
        super("Invalid email or password");
    }
}
