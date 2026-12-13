package runtime.hero.domain.equipment;

public enum Item {
    LONGSWORD(ItemCategory.WEAPON),
    AXE(ItemCategory.WEAPON),
    MACE(ItemCategory.WEAPON),
    DAGGER(ItemCategory.WEAPON),
    BOW(ItemCategory.WEAPON),
    STAFF(ItemCategory.WEAPON),
    LEATHER_ARMOR(ItemCategory.ARMOR),
    CHAIN_MAIL(ItemCategory.ARMOR),
    //H10
    HEALING_POTION(ItemCategory.POTION);

    //H7
    private final ItemCategory category;

    Item(ItemCategory category) {
        this.category = category;
    }

    public ItemCategory getCategory() {
        return category;
    }
    //H7
}
