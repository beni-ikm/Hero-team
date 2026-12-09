package runtime.hero.domain.exception;

public class NegativeCurrentExperienceException extends RuntimeException {
    public NegativeCurrentExperienceException() {
        super("Current experience cannot be negative");
    }
}
