package runtime.hero.domain;

import runtime.hero.domain.abilities.Abilities;
import runtime.hero.domain.classes.HeroClass;
import runtime.hero.domain.equipment.Item;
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

public class Hero {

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
    private final List<Item> equipped;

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
        this.equipped = new ArrayList<>(heroClass.getStartingEquipment());
    }

    public boolean isOwnedBy(PlayerId owner) { return playerId.equals(owner); }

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

    public List<Item> getEquipped() { return List.copyOf(equipped); }

    @Override
    public boolean equals(Object other) { return other instanceof Hero hero && id.equals(hero.id); }

    @Override
    public int hashCode() { return id.hashCode();}

}
