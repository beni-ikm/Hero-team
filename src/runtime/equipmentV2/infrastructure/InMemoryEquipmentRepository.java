package runtime.equipmentV2.infrastructure;

import runtime.equipmentV2.domain.Equipment;
import runtime.equipmentV2.domain.EquipmentRepository;
import runtime.equipmentV2.domain.exception.DuplicateEquipmentException;
import runtime.equipmentV2.domain.partofequipment.EquipmentId;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryEquipmentRepository implements EquipmentRepository {

    private final List<Equipment> equipments;
    private final Map<String, Equipment> byId;

    public InMemoryEquipmentRepository(Collection<Equipment> equipments) {
        Map<String, Equipment> allEquipment = new LinkedHashMap<>();
        for (Equipment equipment : equipments) {
            if (allEquipment.putIfAbsent(equipment.id().value(), equipment) != null) {
                throw new DuplicateEquipmentException(equipment.id());
            }
        }
        this.byId = Collections.unmodifiableMap(allEquipment);
        this.equipments = List.copyOf(byId.values());
    }

    @Override
    public List<Equipment> findAll() {
        return equipments;
    }

    @Override
    public Optional<Equipment> fetchById(EquipmentId id) {
        return Optional.ofNullable(byId.get(id.value()));
    }


}
