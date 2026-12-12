package runtime.hero.application;

import runtime.hero.domain.Hero;
import runtime.hero.domain.abilities.Abilities;
import runtime.hero.domain.abilities.Ability;
import runtime.hero.domain.equipment.Item;

public class HeroOutputMapper {

    public HeroOutput toOutput(Hero hero) {
        Abilities abilities = hero.getAbilities();
        return new HeroOutput(
                hero.getId().value(),
                hero.getPlayerId().value(),
                hero.getName().getName(),
                hero.getSpecies().name(),
                hero.getHeroClass().name(),
                hero.getLevel().getLevel(),
                hero.getExperience().getCurrentExperience(),
                hero.getHitPoints().getCurrentHealth(),
                hero.getHitPoints().getMaxHealth(),
                ability(abilities.getStrength()),
                ability(abilities.getDexterity()),
                ability(abilities.getConstitution()),
                ability(abilities.getIntelligence()),
                ability(abilities.getWisdom()),
                ability(abilities.getCharisma()),
                hero.getEquipped().stream().map(Item::name).toList(),
                hero.getInventory().stream().map(Item::name).toList());
    }

    //H2
    public HeroSummaryOutput toSummary(Hero hero) {
        return new HeroSummaryOutput(
                hero.getId().value(),
                hero.getName().getName(),
                hero.getSpecies().name(),
                hero.getHeroClass().name(),
                hero.getLevel().getLevel());
    }
    //H2

    private static HeroOutput.AbilityOutput ability(Ability ability) {
        return new HeroOutput.AbilityOutput(ability.getScore(), ability.getModifier());
    }
}
