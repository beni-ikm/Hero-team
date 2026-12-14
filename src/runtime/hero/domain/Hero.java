package runtime.hero.domain;

import runtime.hero.domain.abilities.Abilities;
import runtime.hero.domain.classes.HeroClass;
import runtime.hero.domain.equipment.Item;
import runtime.hero.domain.equipment.ItemCategory;
import runtime.hero.domain.exception.EquipmentNotAllowedException;
import runtime.hero.domain.exception.InventoryFullException;
import runtime.hero.domain.exception.ItemNotInInventoryException;
import runtime.hero.domain.exception.NothingEquippedException;
import runtime.hero.domain.exception.WrongEquipmentTypeException;
import runtime.hero.domain.experience.Experience;
import runtime.hero.domain.health.Health;
import runtime.hero.domain.level.Level;
import runtime.hero.domain.name.Name;
import runtime.hero.domain.species.SpeciesTypes;
import runtime.player.domain.PlayerId;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class Hero {

    //H10
    public static final int INVENTORY_CAPACITY = 10;

    private final HeroId id;
    private final PlayerId playerId;
    private final Name name;

    private Level level;
    private Experience experience;
    private final Health hitPoints;

    private final Abilities abilities;

    private final SpeciesTypes species;
    private final HeroClass heroClass;

    private final List<Item> inventory;
    //H7
    private Item weapon;
    private Item armor;

    public Hero(HeroId id, PlayerId playerId, Name name, Level level, Experience experience,
                Abilities abilities, SpeciesTypes species, HeroClass heroClass) {
        this.id = Objects.requireNonNull(id);
        this.playerId = Objects.requireNonNull(playerId);
        this.name = Objects.requireNonNull(name);
        this.level = Objects.requireNonNull(level);
        this.experience = Objects.requireNonNull(experience);
        this.abilities = Objects.requireNonNull(abilities);
        this.species = Objects.requireNonNull(species);
        this.heroClass = Objects.requireNonNull(heroClass);
        this.hitPoints = new Health(heroClass.getBaseHp()
                + abilities.getConstitution().getModifier());
        this.inventory = new ArrayList<>(heroClass.getStartingEquipment());
        for (Item item : heroClass.getStartingEquipment()) {
            putInSlot(item);
        }
    }

    public boolean isOwnedBy(PlayerId owner) { return playerId.equals(owner); }

    //H7
    public void equip(ItemCategory slot, Item item) {
        if (item.getCategory() != slot) {
            throw new WrongEquipmentTypeException(item, slot);
        }
        if (!heroClass.canUse(item)) {
            throw new EquipmentNotAllowedException(heroClass, item);
        }
        if (!inventory.contains(item)) {
            throw new ItemNotInInventoryException(item);
        }
        putInSlot(item);
    }

    private void putInSlot(Item item) {
        switch (item.getCategory()) {
            case WEAPON -> weapon = item;
            case ARMOR -> armor = item;
            default -> { }
        }
    }

    //H8
    public void unequip(ItemCategory slot) {
        if (slot == ItemCategory.WEAPON && weapon != null) {
            weapon = null;
        } else if (slot == ItemCategory.ARMOR && armor != null) {
            armor = null;
        } else {
            throw new NothingEquippedException(slot);
        }
    }

    //H10
    public void addToInventory(Item item) {
        if (inventory.size() >= INVENTORY_CAPACITY) {
            throw new InventoryFullException(INVENTORY_CAPACITY);
        }
        inventory.add(item);
    }

    public boolean isDefeated() {
        return hitPoints.getCurrentHealth() <= 0;
    }

    public void takeDamage(int damage) {
        hitPoints.takeDamage(Math.max(0, damage));
    }

    public void gainExperience(int amount) {
        int totalExperience = Math.addExact(experience.getCurrentExperience(), Math.max(0, amount));
        int oldLevel = level.getLevel();
        LevelingPolicy policy = new LevelingPolicy();
        int targetLevel = policy.targetLevelForXp(totalExperience);
        for (int newLevel = oldLevel + 1; newLevel <= targetLevel; newLevel++) {
            int hitPointGain = Math.max(1,
                    heroClass.getBaseHp() / 2 + abilities.getConstitution().getModifier());
            hitPoints.increaseMaxHealth(hitPointGain);
        }
        level = new Level(targetLevel);
        experience = new Experience(policy.xpForNextLevel(targetLevel), totalExperience);
    }

    public int useHealingPotion(int amount) {
        if (!inventory.remove(Item.HEALING_POTION)) {
            throw new ItemNotInInventoryException(Item.HEALING_POTION);
        }
        int before = hitPoints.getCurrentHealth();
        hitPoints.gainHealth(amount);
        return hitPoints.getCurrentHealth() - before;
    }

    public boolean hasInventorySpace() {
        return inventory.size() < INVENTORY_CAPACITY;
    }

    public void restoreHitPoints() {
        hitPoints.restoreToMaximum();
    }

    public int armorClass() {
        if (armor == Item.CHAIN_MAIL) {
            return 16;
        }
        int dexterityModifier = abilities.getDexterity().getModifier();
        return (armor == Item.LEATHER_ARMOR ? 11 : 10) + dexterityModifier;
    }

    public HeroId getId() { return id; }

    public PlayerId getPlayerId() { return playerId; }

    public Name getName() { return name; }

    public Level getLevel() { return level; }

    public Experience getExperience() { return experience; }

    public Abilities getAbilities() { return abilities; }

    public SpeciesTypes getSpecies() { return species; }

    public HeroClass getHeroClass() { return heroClass; }

    public Health getHitPoints() { return hitPoints; }

    public List<Item> getInventory() { return List.copyOf(inventory); }

    public Optional<Item> getWeapon() { return Optional.ofNullable(weapon); }

    public Optional<Item> getArmor() { return Optional.ofNullable(armor); }

    public List<Item> getEquipped() {
        List<Item> equipped = new ArrayList<>();
        getWeapon().ifPresent(equipped::add);
        getArmor().ifPresent(equipped::add);
        return List.copyOf(equipped);
    }

    @Override
    public boolean equals(Object other) { return other instanceof Hero hero && id.equals(hero.id); }

    @Override
    public int hashCode() { return id.hashCode(); }
}