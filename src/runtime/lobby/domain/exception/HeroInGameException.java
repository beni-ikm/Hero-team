package runtime.lobby.domain.exception;

public class HeroInGameException extends HeroSelectionException {
    public HeroInGameException() {
        super("HERO_IN_GAME", "This hero is already in started game.");
    }
}
