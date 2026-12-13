package runtime.hero.domain.exception;

import runtime.hero.domain.equipment.ItemCategory;

//H8
public class NothingEquippedException extends HeroException {
    public NothingEquippedException(ItemCategory slot) {
        super("NOTHING_EQUIPPED", "The hero has no " + slot.name() + " equipped.");
    }
}
