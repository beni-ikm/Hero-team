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
import runtime.hero.domain.level.Level;
import runtime.hero.domain.name.Name;
import runtime.hero.domain.species.SpeciesTypes;
import runtime.hero.domain.health.Health;
import runtime.player.domain.Player;
import runtime.player.domain.PlayerId;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class Hero {

    //H10
    public static final int INVENTORY_CAPACITY = 10;

    private HeroId id;
    private PlayerId playerId;
    private Name name;

    private Level level;
    private Experience experience;
    private Health hitPoints;

    private Abilities abilities;

    private SpeciesTypes species;
    private HeroClass heroClass;

    private final List<Item> inventory;
    //H7
    private Item weapon;
    private Item armor;
    //H7

    public Hero (HeroId id, PlayerId playerId, Name name, Level level, Experience experience,
                 Abilities abilities, SpeciesTypes species, HeroClass heroClass) {
        this.id = Objects.requireNonNull(id);
        this.playerId = Objects.requireNonNull(playerId);
        this.name = Objects.requireNonNull(name);
        this.level = Objects.requireNonNull(level);
        this.experience = Objects.requireNonNull(experience);
        this.abilities = Objects.requireNonNull(abilities);
        this.species = Objects.requireNonNull(species);
        this.heroClass = Objects.requireNonNull(heroClass);
        this.hitPoints = new Health(heroClass.getBaseHp() +
                abilities.getConstitution().getModifier());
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
        }
    }
    //H7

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
    //H8

    //H10
    public void addToInventory(Item item) {
        if (inventory.size() >= INVENTORY_CAPACITY) {
            throw new InventoryFullException(INVENTORY_CAPACITY);
        }
        inventory.add(item);
    }
    //H10

    public HeroId getId() { return id; }

    public PlayerId getPlayerId() { return playerId; }

    public Name getName() {return name; }

    public Level getLevel() {return level; }

    public Experience getExperience() { return experience; }

    public Abilities getAbilities () { return abilities; }

    public SpeciesTypes getSpecies() { return species; }

    public HeroClass getHeroClass() { return heroClass; }

    public Health getHitPoints() { return hitPoints; }

    public List<Item> getInventory() { return List.copyOf(inventory); }

    //H7
    public Optional<Item> getWeapon() { return Optional.ofNullable(weapon); }

    public Optional<Item> getArmor() { return Optional.ofNullable(armor); }

    public List<Item> getEquipped() {
        List<Item> equipped = new ArrayList<>();
        getWeapon().ifPresent(equipped::add);
        getArmor().ifPresent(equipped::add);
        return List.copyOf(equipped);
    }
    //H7

    @Override
    public boolean equals(Object other) { return other instanceof Hero hero && id.equals(hero.id); }

    @Override
    public int hashCode() { return id.hashCode();}

}
