package runtime.hero.domain.exception;

public class UnknownHeroValueException extends HeroException {
    public UnknownHeroValueException(String field, String value) {
        super("INVALID_REQUEST", "Unknown value for " + field + " : " + value +".");
    }
}
