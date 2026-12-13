package runtime.lobby.domain.exception;

public class HeroSelectionException extends RuntimeException {

    private final String code;

    public HeroSelectionException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String code() {
        return code;
    }
}
