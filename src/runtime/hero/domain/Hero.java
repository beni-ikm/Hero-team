package runtime.hero.domain;

import runtime.hero.domain.abilities.Abilities;
import runtime.hero.domain.classes.HeroClass;
import runtime.hero.domain.experience.Experience;
import runtime.hero.domain.level.Level;
import runtime.hero.domain.name.Name;
import runtime.hero.domain.species.SpeciesTypes;
import runtime.hero.domain.health.Health;
import runtime.player.domain.Player;
import runtime.player.domain.PlayerId;

import java.util.Objects;

public class Hero {

    private PlayerId owner;
    private HeroId id;
    private Name name;

    private Level level;
    private Experience experience;
    private Health hitPoints;

    private Abilities abilities;

    private SpeciesTypes species;
    private HeroClass heroClass;

    public Hero (HeroId id, Name name,
                 Level level, Experience experience,
                 Abilities abilities, SpeciesTypes species, HeroClass heroClass) {
        this.id = Objects.requireNonNull(id);
        this.owner = Objects.requireNonNull(Player.playerId());
        this.name = Objects.requireNonNull(name);
        this.level = Objects.requireNonNull(level);
        this.experience = Objects.requireNonNull(experience);
        this.abilities = Objects.requireNonNull(abilities);
        this.species = Objects.requireNonNull(species);
        this.heroClass = Objects.requireNonNull(heroClass);
        this.hitPoints = Objects.requireNonNull(new Health(this.heroClass.getBaseHp()));
    }

    public boolean isOwnedBy(PlayerId owner) { return owner.equals(owner); }

    public HeroId getId() { return id; }

    public Name getName() {return name; }

    public Level getLevel() {return level; }

    public Experience getExperience() { return experience; }

    public Abilities getAbilities () { return abilities; }

    public SpeciesTypes getSpecies() { return species; }

    public HeroClass getHeroClass() { return heroClass; }

    public Health getHitPoints() { return hitPoints; }

    @Override
    public boolean equals(Object other) { return other instanceof Hero hero && id.equals(hero.id); }

    @Override
    public int hashCode() { return id.hashCode();}

}
