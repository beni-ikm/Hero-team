package runtime.hero.domain;

import runtime.hero.domain.abilities.Ability;
import runtime.hero.domain.classes.HeroClass;
import runtime.hero.domain.experience.Experience;
import runtime.hero.domain.level.Level;
import runtime.hero.domain.mana.Mana;
import runtime.hero.domain.name.Name;
import runtime.hero.domain.species.SpeciesTypes;
import runtime.hero.health.Health;

public class Hero {

    private HeroId id;
    private Name name;

    private Level lvl;
    private Experience xp;
    private Health hp;
    private Mana mp;

    private Ability strength;
    private Ability dexterity;
    private Ability constitution;
    private Ability intelligence;
    private Ability wisdom;
    private Ability charisma;

    private SpeciesTypes race;
    private HeroClass heroClass;

    public Hero (HeroId id, Name name,
                 Level lvl, Experience xp, Health hp, Mana mp,
                 Ability strength, Ability dexterity, Ability constitution,
                 Ability intelligence, Ability wisdom, Ability charisma,
                 SpeciesTypes race, HeroClass heroClass) {

    }
}
