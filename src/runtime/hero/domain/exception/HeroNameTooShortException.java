package runtime.hero.domain.exception;

public class HeroNameTooShortException extends RuntimeException {
    public HeroNameTooShortException(String message) {

        super("The name : "+message+" you've given is too short.");
    }
}
