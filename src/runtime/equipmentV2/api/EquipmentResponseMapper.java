package runtime.equipmentV2.api;

import runtime.equipmentV2.application.EquipmentOutput;
import runtime.equipmentV2.domain.exception.IllegalEquipmentTypeException;

public class EquipmentResponseMapper {

    public EquipmentResponse toResponse(EquipmentOutput output){

        if(output instanceof EquipmentOutput.Weapon(
                String id,
                String name,
                String type,
                String damageDie,
                String ability
        )) {
            return new EquipmentResponse.Weapon(
                    id,
                    name,
                    type,
                    damageDie,
                    ability);
        }
        if(output instanceof EquipmentOutput.Armor(
                String id,
                String name,
                String type,
                String category,
                int baseArmorClass,
                String ability
        )) {
            return new EquipmentResponse.Armor(
                    id,
                    name,
                    type,
                    category,
                    baseArmorClass,
                    ability
            );
        }
        if(output instanceof EquipmentOutput.Potion(
                String id,
                String name,
                String type,
                String healing
        )) {
            return new EquipmentResponse.Potion(
            id,
            name,
            type,
            healing
            );
        }


        throw new IllegalEquipmentTypeException(output.toString());

    }


}
