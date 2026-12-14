package runtime.hero.domain.exception;

public class InvalidAbilityValueException extends HeroException {

    public InvalidAbilityValueException(String ability) {
        super("IVALID_ABILITY_SCORE", "The ability " + ability + " has to be between 3 and 20.");
    }
}
