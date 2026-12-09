package runtime.hero.domain.exception;

public class NegativeMaxExperienceException extends RuntimeException {
    public NegativeMaxExperienceException() {
        super("Max experience cannot be negative");
    }
}
