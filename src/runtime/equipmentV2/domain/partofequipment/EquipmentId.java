package runtime.equipmentV2.domain.partofequipment;

import java.util.Objects;
import java.util.UUID;

public record EquipmentId(String value) {

    public EquipmentId {
        if (value == null || value.isBlank()) {
            Objects.requireNonNull(value);
        }
    }

}
