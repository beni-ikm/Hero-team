package runtime.equipmentV2.domain.exception;

public class InvalidDiceExpressionException extends EquipmentException {
    public InvalidDiceExpressionException() {
        super("Dice used must have had contained at least 1 dice, at least 2 sides and a bonus of more than 0");
    }
}
