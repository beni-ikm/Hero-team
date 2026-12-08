package runtime.equipmentV2.domain.exception;

import runtime.equipmentV2.domain.partofequipment.EquipmentId;

public class EquipmentNotFoundException extends EquipmentException {
    public EquipmentNotFoundException(EquipmentId id) {
        super("Equipment with id " + id.value() + " not found.");
    }
}
