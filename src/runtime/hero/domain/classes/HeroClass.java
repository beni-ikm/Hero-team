package runtime.hero.domain.classes;

import runtime.hero.domain.equipment.Item;

import java.util.List;

public enum HeroClass {

    WARRIOR(12, List.of(Item.LONGSWORD, Item.CHAIN_MAIL)),
    RANGER(10, List.of(Item.BOW, Item.LEATHER_ARMOR));

    private final int baseHp;
    private final List<Item> startingEquipment;

    HeroClass(int baseHp, List<Item> startingEquipment) {
        this.baseHp = baseHp;
        this.startingEquipment = startingEquipment;
    }

    public int getBaseHp() {
        return baseHp;
    }

    public List<Item> getStartingEquipment() {
        return startingEquipment;
    }

}
