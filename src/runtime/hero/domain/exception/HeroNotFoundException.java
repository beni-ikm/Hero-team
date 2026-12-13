package runtime.hero.domain.exception;

public class HeroNotFoundException extends HeroException {
    public HeroNotFoundException() {
        super(404, "HERO_NOT_FOUND", "Hero not found.");
    }
}