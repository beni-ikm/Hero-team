package runtime.hero.domain.exception;

public class NegativeCurrentExperienceException extends HeroException {

    public NegativeCurrentExperienceException() {
        super("INVALID_REQUEST", "The experience cannot be negative.");
    }
}
