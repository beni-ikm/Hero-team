package runtime.hero.domain.classes;

import runtime.hero.domain.equipment.Item;

import java.util.List;
import java.util.Set;

import static runtime.hero.domain.equipment.Item.*;

public enum HeroClass {

    // Guerrier : armes de mêlée; armures légères et lourdes
    WARRIOR(12, List.of(LONGSWORD, CHAIN_MAIL),
            Set.of(LONGSWORD, AXE, MACE, DAGGER, STAFF, LEATHER_ARMOR, CHAIN_MAIL)),
    // Rôdeur : arcs, dagues, épées; armures légères
    RANGER(10, List.of(BOW, LEATHER_ARMOR),
            Set.of(BOW, DAGGER, LONGSWORD, LEATHER_ARMOR));

    private final int baseHp;
    private final List<Item> startingEquipment;
    //H7
    private final Set<Item> usableItems;

    HeroClass(int baseHp, List<Item> startingEquipment, Set<Item> usableItems) {
        this.baseHp = baseHp;
        this.startingEquipment = startingEquipment;
        this.usableItems = usableItems;
    }

    public int getBaseHp() {
        return baseHp;
    }

    public List<Item> getStartingEquipment() {
        return startingEquipment;
    }

    //H7
    public boolean canUse(Item item) {
        return usableItems.contains(item);
    }

}
