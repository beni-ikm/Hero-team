package runtime.hero.domain.exception;

import runtime.hero.domain.equipment.Item;

//H7
public class ItemNotInInventoryException extends HeroException {
    public ItemNotInInventoryException(Item item) {
        super("ITEM_NOT_IN_INVENTORY", item.name() + " is not in the hero's inventory.");
    }
}
