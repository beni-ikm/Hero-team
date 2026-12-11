package runtime.hero.domain.exception;

public abstract class HeroException extends RuntimeException {

    private final String code;

    public HeroException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String code() {
        return code;
    }

}
