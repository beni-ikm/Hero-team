package runtime.bestiary.domain.exception;

public class CreatureNotFoundException extends BestiaryException {
    public CreatureNotFoundException(String creatureName) {
        super("La créature '" + creatureName + "' est introuvable dans le bestiaire.");
    }
}
