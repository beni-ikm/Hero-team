package runtime.hero.domain.exception;

public class HeroNotFoundException extends HeroException {
    public HeroNotFoundException(String heroId) {
        super("HERO_NOT_FOUND", "Hero : " + heroId + " not found in the app.");
    }
}
