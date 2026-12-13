package runtime.equipmentV2.domain.exception;

public class IllegalEquipmentTypeException extends EquipmentException {
    public IllegalEquipmentTypeException(String output) {
        super("Unknown equipment output " + output);
    }
}
