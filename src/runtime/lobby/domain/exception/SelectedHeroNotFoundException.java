package runtime.lobby.domain.exception;

public class SelectedHeroNotFoundException extends HeroSelectionException {
    public SelectedHeroNotFoundException(String heroId) {
        super("HERO_NOT_FOUND", "Hero : " + heroId + ", not found.");
    }
}
