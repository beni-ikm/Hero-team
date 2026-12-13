package runtime.hero.domain.exception;

import runtime.hero.domain.classes.HeroClass;
import runtime.hero.domain.equipment.Item;

//H7
public class EquipmentNotAllowedException extends HeroException {
    public EquipmentNotAllowedException(HeroClass heroClass, Item item) {
        super("EQUIPMENT_NOT_ALLOWED", "A " + heroClass.name() + " cannot use " + item.name() + ".");
    }
}
