package runtime.session.domain.exception;

public class NotAuthenticatedException extends SessionException {
    public NotAuthenticatedException() { super("Authentification requise");
    }
}
