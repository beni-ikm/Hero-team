package runtime.hero.domain.equipment;

public enum Item {
    LONGSWORD(ItemCategory.WEAPON, "longsword", "Épée longue"),
    AXE(ItemCategory.WEAPON, "axe", "Hache"),
    MACE(ItemCategory.WEAPON, "mace", "Masse"),
    DAGGER(ItemCategory.WEAPON, "dagger", "Dague"),
    BOW(ItemCategory.WEAPON, "bow", "Arc"),
    STAFF(ItemCategory.WEAPON, "staff", "Bâton"),
    LEATHER_ARMOR(ItemCategory.ARMOR, "leather-armor", "Armure de cuir"),
    CHAIN_MAIL(ItemCategory.ARMOR, "chain-mail", "Armure de mailles"),
    HEALING_POTION(ItemCategory.POTION, "healing-potion", "Potion de soin");

    private final ItemCategory category;
    private final String catalogId;
    private final String displayName;

    Item(ItemCategory category, String catalogId, String displayName) {
        this.category = category;
        this.catalogId = catalogId;
        this.displayName = displayName;
    }

    public ItemCategory getCategory() {
        return category;
    }

    public String catalogId() {
        return catalogId;
    }

    public String displayName() {
        return displayName;
    }

    public static Item fromCatalogId(String rawId) {
        if (rawId != null) {
            for (Item item : values()) {
                if (item.catalogId.equalsIgnoreCase(rawId)
                        || item.name().equalsIgnoreCase(rawId)) {
                    return item;
                }
            }
        }
        throw new runtime.hero.domain.exception.EquipmentNotFoundException(rawId);
    }
}
