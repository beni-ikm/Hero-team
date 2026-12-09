package runtime.hero.domain.exception;

public class InvalidHeroNameException extends RuntimeException {
    public InvalidHeroNameException(String message) {

        super("The provided hero name : "+message+" does not respect the format.");
    }
}
