package runtime.hero.domain.exception;

public class InvalidAbilityValueException extends RuntimeException {
    public InvalidAbilityValueException(String value) {

        super("The value given to the "+ value +" attribute should be between 3 and 18.");
    }
}
