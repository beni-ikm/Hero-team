package runtime.hero.domain;

import runtime.hero.domain.name.Name;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Hero {

    private Name name;
    UUID uuid;
    private String ownerId;
    private int hp = 100;
    private int maxHp = 100;
    private int xp = 0;
    private int level = 1;
    private int baseAttack = 15;
    private final Map<String, Integer> inventory = new HashMap<>();

    public UUID uuid() {
        return uuid;
    }

    public Hero(Name name) {
        this.name = name;
    }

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