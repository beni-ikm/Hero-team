package runtime.hero.domain.exception;

public class HeroForbiddenException extends HeroException {
    public HeroForbiddenException() {
        super("FORBIDDEN", "You can only view your own heroes.");
    }
}
