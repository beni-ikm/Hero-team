package runtime.session.domain.exception;

public class SessionPlayerIdNotFoundException extends RuntimeException {
    public SessionPlayerIdNotFoundException() {
        super("Player id was not found");
    }
}
