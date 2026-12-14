package runtime.hero.domain.exception;

public class InvalidTargetException extends HeroException {
    public InvalidTargetException() {
        super(422, "INVALID_TARGET", "A hero cannot attack itself.");
    }
}
