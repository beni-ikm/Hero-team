package runtime.hero.domain.exception;

public class InvalidAttributeValueException extends RuntimeException {
    public InvalidAttributeValueException(String value) {

        super("The value given to the "+ value +" attribute should be between 3 and 18.");
    }
}
