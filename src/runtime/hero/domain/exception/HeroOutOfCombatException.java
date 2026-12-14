package runtime.hero.domain.exception;

public class HeroOutOfCombatException extends HeroException {

    public HeroOutOfCombatException() {
        super(409, "HERO_OUT_OF_COMBAT", "Hero is out of combat.");
    }

    public HeroOutOfCombatException(String description) {
        super(409, "HERO_OUT_OF_COMBAT", description);
    }
}