package runtime.equipmentV2.domain;

import runtime.equipmentV2.domain.partofequipment.EquipmentId;

import java.util.List;

public interface EquipmentRepository {

    List<Equipment> findAll();

    //pour E2, ne va pas être implémenter pour E1
    //Equipment fetchById(EquipmentId id);

}
