package runtime.hero.application;

import runtime.hero.domain.equipment.ItemCategory;

//H7
public record EquipItemCommand(
        String playerId,
        String heroId,
        ItemCategory slot,
        String item) {
}
