package runtime.hero.domain.exception;

public class HeroNameTooLongException extends RuntimeException {
    public HeroNameTooLongException(String message) {

        super("The name : "+message+" you've given is too long.");
    }
}
