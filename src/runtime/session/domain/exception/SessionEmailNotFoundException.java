package runtime.session.domain.exception;

public class SessionEmailNotFoundException extends SessionException {
    public SessionEmailNotFoundException() {
        super("Email was not found");
    }
}
