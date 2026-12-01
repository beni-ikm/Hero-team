package runtime.equipmentV2.domain.exception;

import runtime.equipmentV2.domain.Equipment;
import runtime.equipmentV2.domain.partofequipment.EquipmentId;

public class DuplicateEquipmentException extends EquipmentException {
    public DuplicateEquipmentException(EquipmentId id) {
        super("Equipment with id "+ id.value() +" already exists");
    }
}
