package runtime.hero.domain.exception;

public class HeroNameTakenException extends HeroException {

    public HeroNameTakenException(String name) {
        super("HERO_NAME_TAKEN","The name : " + name + " is already in use.");
    }
}
