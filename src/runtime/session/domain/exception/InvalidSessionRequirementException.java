package runtime.session.domain.exception;

public class InvalidSessionRequirementException extends SessionException {
    public InvalidSessionRequirementException() {
        super("Missing required field");
    }
}
