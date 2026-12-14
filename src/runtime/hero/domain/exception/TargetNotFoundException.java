package runtime.hero.domain.exception;

public class TargetNotFoundException extends HeroNotFoundException {
    public TargetNotFoundException(String targetId) {
        super(targetId);
    }

    @Override
    public String code() {
        return "TARGET_NOT_FOUND";
    }

    @Override
    public String getMessage() {
        return "Target hero not found: " + super.getMessage();
    }
}
