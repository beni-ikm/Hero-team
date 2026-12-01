package runtime.game.domain.exception;

public abstract class GameException extends RuntimeException {

    private final String code;

    protected GameException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String code() {
        return code;
    }
}
