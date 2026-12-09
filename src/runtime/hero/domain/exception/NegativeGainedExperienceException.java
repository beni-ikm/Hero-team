package runtime.hero.domain.exception;

public class NegativeGainedExperienceException extends RuntimeException {
    public NegativeGainedExperienceException() {
        super("Gained experience cannot be negative");
    }
}
