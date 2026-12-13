package runtime.hero.domain.exception;

public class HeroForbiddenException extends HeroException {
    public HeroForbiddenException() {
        super(403, "FORBIDDEN", "Hero does not belong to this player.");
    }
}