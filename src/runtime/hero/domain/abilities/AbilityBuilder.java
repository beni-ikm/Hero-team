package runtime.hero.domain.abilities;

import runtime.hero.domain.species.SpeciesTypes;

public class AbilityBuilder {

    private int heroStrength;
    private int heroDexterity;
    private int heroConstitution;
    private int heroIntelligence;
    private int heroWisdom;
    private int heroCharisma;
    private SpeciesTypes race;
    private Abilities abilities;

    public AbilityBuilder(int heroStrength, int heroDexterity, int heroConstitution,
                          int heroIntelligence, int heroWisdom, int heroCharisma,
                          SpeciesTypes race) {
        this.heroStrength = heroStrength;
        this.heroDexterity = heroDexterity;
        this.heroConstitution = heroConstitution;
        this.heroIntelligence = heroIntelligence;
        this.heroWisdom = heroWisdom;
        this.heroCharisma = heroCharisma;
        this.race = race;
        this.abilities = setUpAbilities();
    }

    public int getAbilitySpeciesModifier(AbilityTypes attributeType) {
        return race.getSpeciesModifiers().getOrDefault(attributeType, 0);
    }

    public Abilities setUpAbilities() {

        Ability strength = new Ability(AbilityTypes.STRENGTH, heroStrength, getAbilitySpeciesModifier(AbilityTypes.STRENGTH));
        Ability dexterity = new Ability(AbilityTypes.DEXTERITY, heroDexterity, getAbilitySpeciesModifier(AbilityTypes.DEXTERITY));
        Ability constitution = new Ability(AbilityTypes.CONSTITUTION, heroConstitution, getAbilitySpeciesModifier(AbilityTypes.CONSTITUTION));
        Ability intelligence = new Ability(AbilityTypes.INTELLIGENCE, heroIntelligence, getAbilitySpeciesModifier(AbilityTypes.INTELLIGENCE));
        Ability wisdom = new Ability(AbilityTypes.WISDOM, heroWisdom, getAbilitySpeciesModifier(AbilityTypes.WISDOM));
        Ability charisma = new Ability(AbilityTypes.CHARISMA, heroCharisma, getAbilitySpeciesModifier(AbilityTypes.CHARISMA));

        return new Abilities(strength, dexterity, constitution, intelligence, wisdom, charisma);

    }

}
