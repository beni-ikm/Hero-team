package runtime.equipmentV2.domain;

import runtime.equipmentV2.domain.partofequipment.EquipmentId;

import java.util.List;
import java.util.Optional;

public interface EquipmentRepository {

    List<Equipment> findAll();


    Optional<Equipment> fetchById(EquipmentId id);

}
