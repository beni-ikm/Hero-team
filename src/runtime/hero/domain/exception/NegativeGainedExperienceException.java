package runtime.hero.domain.exception;

public class NegativeGainedExperienceException extends HeroException {
    public NegativeGainedExperienceException() {
        super("INVALID_REQUEST", "The acquired experience cannot be negative.");
    }
}
