package runtime.game.domain.exception;

public class InvalidPartySizeException extends GameException {

    public InvalidPartySizeException(int minimumSize, int maximumSize) {
        super("INVALID_PARTY_SIZE",
                "A party must have between " + minimumSize + " and " + maximumSize + " heroes.");
    }
}
