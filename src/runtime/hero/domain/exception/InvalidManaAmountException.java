package runtime.hero.domain.exception;

public class InvalidManaAmountException extends RuntimeException {
    public InvalidManaAmountException() {

        super("Your mages mana pool has emptied");
    }
}
