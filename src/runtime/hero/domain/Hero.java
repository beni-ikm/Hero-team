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

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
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

    public boolean isOwnedBy(String playerId) {
        return ownerId != null && ownerId.equals(playerId);
    }

    public boolean isDefeated() {
        return hp <= 0;
    }

    public int hp() {
        return hp;
    }

    public int maxHp() {
        return maxHp;
    }

    public int level() {
        return level;
    }

    public int xp() {
        return xp;
    }

    public int rollAttackDamage(Dice dice, LevelingPolicy levelingPolicy) {
        int roll = dice != null ? dice.roll(6) : 3;
        return Math.max(1, baseAttack + roll + (level - 1) * 2);
    }

    public void receiveDamage(int damage, LevelingPolicy levelingPolicy) {
        this.hp = Math.max(0, this.hp - Math.max(0, damage));
    }

    public void gainXp(int amount, LevelingPolicy levelingPolicy) {
        this.xp += Math.max(0, amount);
        int threshold = levelingPolicy != null ? levelingPolicy.xpForNextLevel(level) : level * 100;
        while (this.xp >= threshold) {
            this.xp -= threshold;
            this.level++;
            this.maxHp += 20;
            this.hp = this.maxHp;
            threshold = levelingPolicy != null ? levelingPolicy.xpForNextLevel(level) : level * 100;
        }
    }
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

    public boolean hasItem(String itemId) {
        return inventory.getOrDefault(itemId, 0) > 0;
    }

    public int healWithItem(String itemId, int healAmount) {
        int count = inventory.getOrDefault(itemId, 0);
        if (count <= 0) {
            return 0;
        }
        if (count == 1) {
            inventory.remove(itemId);
        } else {
            inventory.put(itemId, count - 1);
        }
        int before = this.hp;
        this.hp = Math.min(this.maxHp, this.hp + Math.max(0, healAmount));
        return this.hp - before;
    }
    public Hero(UUID uuid, Name name, String ownerId) {
        this(name);
        this.uuid = uuid;
        this.ownerId = ownerId;
    }
    public void assignOwner(String ownerId) {
        this.ownerId = ownerId;
    }

    public void addItem(String itemId, int quantity) {
        if (quantity <= 0) {
            return;
        }
        inventory.merge(itemId, quantity, Integer::sum);
    }
}