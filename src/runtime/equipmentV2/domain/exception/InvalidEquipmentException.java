package runtime.equipmentV2.domain.exception;

import runtime.equipmentV2.domain.partofequipment.EquipmentType;

public class InvalidEquipmentException extends EquipmentException {
    public InvalidEquipmentException(EquipmentType type) {
        super("Equipment of type " + type + " has missing or unexpected properties");
    }
}
