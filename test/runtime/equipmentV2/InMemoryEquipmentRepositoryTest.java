package runtime.equipmentV2;

import org.junit.jupiter.api.Test;
import runtime.equipmentV2.domain.Equipment;
import runtime.equipmentV2.domain.EquipmentFactory;
import runtime.equipmentV2.domain.exception.DuplicateEquipmentException;
import runtime.equipmentV2.domain.partofequipment.Ability;
import runtime.equipmentV2.domain.partofequipment.EquipmentType;
import runtime.equipmentV2.infrastructure.EquipmentSeed;
import runtime.equipmentV2.infrastructure.InMemoryEquipmentRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class InMemoryEquipmentRepositoryTest {

    @Test
    void seedContain_ExactNumberOfItemsExcludedFists_isAccepted() {
        List<Equipment> items = EquipmentSeed.items();

        assertEquals(9, items.size());

        long weapons = items.stream().filter(e -> e.type() == EquipmentType.WEAPON).count();
        long armors = items.stream().filter(e -> e.type() == EquipmentType.ARMOR).count();
        long potions = items.stream().filter(e -> e.type() == EquipmentType.POTION).count();

        assertEquals(6, weapons);
        assertEquals(2, armors);
        assertEquals(1, potions);

        boolean containsFists = items.stream()
                .anyMatch(e -> e.id().value().equalsIgnoreCase("fists")
                        || e.id().value().equalsIgnoreCase("poings")
                        || e.name().value().equalsIgnoreCase("Poings"));
        assertFalse(containsFists);
    }

    @Test
    @SuppressWarnings("DataFlowIssue")
    void repositoryIsImmutable_RejectedIfChangement_isThrown() {
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository(EquipmentSeed.items());
        EquipmentFactory factory = new EquipmentFactory();
        Equipment newWeapon = factory
                .createWeapon("spear", "Lance", 1, 6, Ability.STRENGTH);

        List<Equipment> catalog = repository.findAll();

        assertThrows(UnsupportedOperationException.class, () -> catalog.add(newWeapon));
        assertThrows(UnsupportedOperationException.class, catalog::clear);
    }

    @Test
    void repository_RejectsDuplicatedItems_isThrown() {
        EquipmentFactory factory = new EquipmentFactory();
        Equipment first = factory.createWeapon("axe", "Hache", 1, 10, Ability.STRENGTH);
        Equipment duplicate = factory.createWeapon("axe", "Hache double", 1, 12, Ability.STRENGTH);

        assertThrows(DuplicateEquipmentException.class,
                () -> new InMemoryEquipmentRepository(List.of(first, duplicate)));
    }

}
