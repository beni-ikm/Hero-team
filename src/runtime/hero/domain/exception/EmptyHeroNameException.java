package runtime.hero.domain.exception;

public class EmptyHeroNameException extends RuntimeException {
    public EmptyHeroNameException() {

        super("The hero's name cannot be left empty");
    }
}
