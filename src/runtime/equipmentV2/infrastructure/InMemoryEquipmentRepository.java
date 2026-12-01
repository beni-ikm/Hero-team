package runtime.equipmentV2.infrastructure;

import javassist.bytecode.DuplicateMemberException;
import runtime.equipmentV2.domain.Equipment;
import runtime.equipmentV2.domain.EquipmentRepository;
import runtime.equipmentV2.domain.exception.DuplicateEquipmentException;
import runtime.equipmentV2.domain.exception.EquipmentNotFoundException;
import runtime.equipmentV2.domain.partofequipment.EquipmentId;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryEquipmentRepository implements EquipmentRepository {

    private final List<Equipment> equipments;

    public InMemoryEquipmentRepository(Collection<Equipment> equipments) {
        Map<String, Equipment> byId = new LinkedHashMap<>();
        for (Equipment equipment : equipments) {
            if (byId.putIfAbsent(equipment.id().value(), equipment) != null) {
                throw new DuplicateEquipmentException(equipment.id());
            }
        }
        this.equipments = List.copyOf(byId.values());
    }

    @Override
    public List<Equipment> findAll() {
        return equipments;
    }



}
