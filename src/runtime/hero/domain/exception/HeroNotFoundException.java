package runtime.hero.domain.exception;

public class HeroNotFoundException extends HeroException {

    public HeroNotFoundException(String heroId) {
        super(404, "HERO_NOT_FOUND", "Hero " + heroId + " was not found.");
    }
}