package runtime.hero.domain;

import runtime.hero.domain.abilities.Abilities;
import runtime.hero.domain.abilities.AbilityBuilder;
import runtime.hero.domain.classes.HeroClass;
import runtime.hero.domain.experience.Experience;
import runtime.hero.domain.level.Level;
import runtime.hero.domain.name.Name;
import runtime.hero.domain.species.SpeciesTypes;

public class HeroFactory {

    public Hero create(String nameValue, int levelValue, int experienceValue,
                       int strengthValue, int dexterityValue, int constitutionValue,
                       int intelligenceValue, int wisdomValue, int charismaValue,
                       String speciesValue, String heroClassValue) {

        HeroId id = HeroId.generate();
        Name name = new Name(nameValue);
        Level level = new Level(levelValue);
        Experience experience = new Experience(level.getRequiredExperienceForNextLevel(), experienceValue);

        SpeciesTypes species = SpeciesTypes.valueOf(speciesValue);
        HeroClass heroClass = HeroClass.valueOf(heroClassValue);

        Abilities abilities = new AbilityBuilder(strengthValue, dexterityValue, constitutionValue,
                intelligenceValue, wisdomValue, charismaValue, species).setUpAbilities();

        return new Hero(id, name, level,experience, abilities, species, heroClass);
    }

}
