package runtime.hero.domain;

import runtime.hero.domain.abilities.Abilities;
import runtime.hero.domain.abilities.AbilityBuilder;
import runtime.hero.domain.classes.HeroClass;
import runtime.hero.domain.exception.UnknownHeroValueException;
import runtime.hero.domain.experience.Experience;
import runtime.hero.domain.level.Level;
import runtime.hero.domain.name.Name;
import runtime.hero.domain.species.SpeciesTypes;
import runtime.player.domain.PlayerId;

public class HeroFactory {

    public Hero create(String idValue, String ownerValue, String nameValue,
                       String speciesValue, String heroClassValue,
                       int strengthValue, int dexterityValue, int constitutionValue,
                       int intelligenceValue, int wisdomValue, int charismaValue) {

        SpeciesTypes species = parse(SpeciesTypes.class, speciesValue, "species");
        HeroClass heroClass = parse(HeroClass.class, heroClassValue, "heroClass");
        Name name = new Name(nameValue);

        Level level = new Level(Level.MIN_LEVEL);
        Abilities abilities = new AbilityBuilder(strengthValue, dexterityValue, constitutionValue,
                intelligenceValue, wisdomValue, charismaValue, species).setUpAbilities();

        return new Hero(new HeroId(idValue), new PlayerId(ownerValue), name, level,
                level.initialExperience(), abilities, species, heroClass);
    }

    private static <E extends Enum<E>> E parse(Class<E> type, String value, String field) {
        try {
            return Enum.valueOf(type, value);
        } catch (IllegalArgumentException e) {
            throw new UnknownHeroValueException(field, value);
        }
    }

}
