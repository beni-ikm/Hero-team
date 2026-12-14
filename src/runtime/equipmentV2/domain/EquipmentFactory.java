package runtime.equipmentV2.domain;

import runtime.equipmentV2.domain.partofequipment.*;

public class EquipmentFactory {

    public Equipment createWeapon(
            String id,
            String name,
            int diceCount,
            int diceSides,
            Ability ability) {
        return new Equipment(
                new EquipmentId(id),
                new EquipmentName(name),
                EquipmentType.WEAPON,
                DiceExpression.withoutBonus(diceCount, diceSides),
                ability,
                null,
                null,
                null
        );
    }

    public Equipment createArmor(
            String id,
            String name,
            ArmorCategory category,
            int baseArmorClass,
            Ability addedAbility){
        return new Equipment(
                new EquipmentId(id),
                new EquipmentName(name),
                EquipmentType.ARMOR,
                null,
                addedAbility,
                category,
                new ArmorClass(baseArmorClass),
                null
        );
    }

    public Equipment createPotions(
            String id,
            String name,
            int diceCount,
            int diceSides,
            int bonus){
        return new Equipment(
                new EquipmentId(id),
                new EquipmentName(name),
                EquipmentType.POTION,
                null,
                null,
                null,
                null,
                DiceExpression.withBonus(diceCount, diceSides, bonus)
        );
    }

}
