package runtime.equipmentV2.application;

import runtime.equipmentV2.domain.Equipment;
import runtime.equipmentV2.domain.partofequipment.Ability;

public class EquipmentOutPutMapper {

    public EquipmentOutput toOutput(Equipment equipment){
        String id = equipment.id().value();
        String name = equipment.name().value(); 
        String type = equipment.type().name();
        
        return switch (equipment.type()) {
            case WEAPON -> new EquipmentOutput.Weapon(
                    id,
                    name,
                    type,
                    equipment.damageDie().orElseThrow().valueToString(),
                    equipment.ability().orElseThrow().name()
            );
            case ARMOR -> new EquipmentOutput.Armor(
                    id,
                    name,
                    type,
                    equipment.category().orElseThrow().name(),
                    equipment.baseArmorClass().orElseThrow().value(),
                    equipment.ability().map(Ability::name).orElse(null)
            );
            case POTION -> new EquipmentOutput.Potion(
                    id,
                    name,
                    type,
                    equipment.healing().orElseThrow().valueToString()
            );
        };

    }
}

