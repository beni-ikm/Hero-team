package runtime.equipmentV2.application;

public sealed interface EquipmentOutput {


        String id();

        record Weapon(
                String id,
                String name,
                String type,
                String damageDie,
                String ability) implements EquipmentOutput {}

        record Armor(String id,
                     String name,
                     String type,
                     String category,
                     int baseArmorClass,
                     String ability) implements EquipmentOutput {}

        record Potion(
                String id,
                String name,
                String type,
                String healing) implements EquipmentOutput {}



}


