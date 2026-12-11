package runtime.hero.domain.exception;

public class InvalidHeroNameException extends HeroException {

    public InvalidHeroNameException(String name) {

        super("INVALID_HERO_NAME", "Invalid name : " + name + "" +
                ". It has to be between 2 and 30 characters, " +
                "letters and spaces only, withouth space at the beginning nor at the end.");
    }
}
