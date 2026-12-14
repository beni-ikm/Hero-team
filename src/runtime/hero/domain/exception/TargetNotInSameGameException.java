package runtime.hero.domain.exception;

public class TargetNotInSameGameException extends HeroException {
    public TargetNotInSameGameException() {
        super(409, "TARGET_NOT_IN_SAME_GAME", "Target hero is not in the same active game.");
    }
}
