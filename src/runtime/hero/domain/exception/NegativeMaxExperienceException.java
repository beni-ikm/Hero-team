package runtime.hero.domain.exception;

public class NegativeMaxExperienceException extends HeroException {

    public NegativeMaxExperienceException() {
        super("INVALID_REQUEST", "The max experience cannot be negative.");
    }
}
