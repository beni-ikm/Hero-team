package runtime.equipmentV2.domain.exception;

public class InvalidArmorClassException extends EquipmentException {
    public InvalidArmorClassException() {
        super("The defence on the armor cannot go below 0");
    }
}
