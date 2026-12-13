package runtime.hero.domain.exception;

import runtime.hero.domain.equipment.Item;
import runtime.hero.domain.equipment.ItemCategory;

//H7
public class WrongEquipmentTypeException extends HeroException {
    public WrongEquipmentTypeException(Item item, ItemCategory expected) {
        super("WRONG_EQUIPMENT_TYPE", item.name() + " is not a " + expected.name() + ".");
    }
}
