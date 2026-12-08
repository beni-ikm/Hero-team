package runtime.equipmentV2.api;

public sealed interface EquipmentResponse {

    record Weapon(
            String id,
            String name,
            String type,
            String damageDie,
            String ability) implements EquipmentResponse {}

    record Armor(String id,
                 String name,
                 String type,
                 String category,
                 int baseArmorClass,
                 String ability) implements EquipmentResponse {}

    record Potion(
            String id,
            String name,
            String type,
            String healing) implements EquipmentResponse {}


}
