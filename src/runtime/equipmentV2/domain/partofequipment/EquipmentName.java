package runtime.equipmentV2.domain.partofequipment;

import runtime.equipmentV2.domain.exception.InvalidEquipmentNameException;

public record EquipmentName(String value) {

    public EquipmentName {
        if (value == null || value.isBlank()){
            throw new InvalidEquipmentNameException();
        }
    }

}
