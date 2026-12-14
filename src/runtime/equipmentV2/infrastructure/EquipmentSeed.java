package runtime.equipmentV2.infrastructure;

import runtime.equipmentV2.domain.Equipment;
import runtime.equipmentV2.domain.EquipmentFactory;
import runtime.equipmentV2.domain.partofequipment.Ability;
import runtime.equipmentV2.domain.partofequipment.ArmorCategory;

import java.util.List;

public final class EquipmentSeed {

    private EquipmentSeed(){}

    public static List<Equipment> items() {
        EquipmentFactory factory = new EquipmentFactory();
        return List.of(
                factory.createWeapon("longsword", "Épée longue", 1,  8, Ability.STRENGTH),
                factory.createWeapon("axe", "Hache", 1, 10, Ability.STRENGTH),
                factory.createWeapon("mace", "Masse", 1, 6, Ability.STRENGTH),
                factory.createWeapon("dagger", "Dague", 1, 4, Ability.DEXTERITY),
                factory.createWeapon("bow", "Arc", 1, 8, Ability.DEXTERITY),
                factory.createWeapon("staff", "Bâton", 1, 6, Ability.STRENGTH),
                factory.createArmor("leather-armor", "Armure de cuir", ArmorCategory.LIGHT, 11, Ability.DEXTERITY),
                factory.createArmor("chain-mail", "Armure de mailles", ArmorCategory.HEAVY, 16, null),
                factory.createPotions("healing-potion", "Potion de soin", 2, 4, 2)
        );
    }

}
