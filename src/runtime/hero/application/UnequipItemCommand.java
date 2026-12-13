package runtime.hero.application;

import runtime.hero.domain.equipment.ItemCategory;

//H8
public record UnequipItemCommand(
        String playerId,
        String heroId,
        ItemCategory slot) {
}
