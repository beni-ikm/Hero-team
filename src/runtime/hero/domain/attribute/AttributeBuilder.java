package runtime.hero.domain.attribute;

import runtime.hero.domain.race.RaceTypes;

public class AttributeBuilder {

    private int heroStrength;
    private int heroDexterity;
    private int heroConstitution;
    private int heroIntelligence;
    private int heroWisdom;
    private int heroCharisma;
    private RaceTypes race;
    private Attributes attributes;

    public AttributeBuilder (int heroStrength, int heroDexterity, int heroConstitution,
                             int heroIntelligence, int heroWisdom, int heroCharisma,
                             RaceTypes race) {
        this.heroStrength = heroStrength;
        this.heroDexterity = heroDexterity;
        this.heroConstitution = heroConstitution;
        this.heroIntelligence = heroIntelligence;
        this.heroWisdom = heroWisdom;
        this.heroCharisma = heroCharisma;
        this.race = race;
        this.attributes = setUpAttributes();
    }

    public int getAttributeRaceModifier (AttributeTypes attributeType) {
        return race.getRaceModifiers().getOrDefault(attributeType, 0);
    }

    public Attributes setUpAttributes () {

        Attribute strength = new Attribute(AttributeTypes.STRENGTH, heroStrength, getAttributeRaceModifier(AttributeTypes.STRENGTH));
        Attribute dexterity = new Attribute(AttributeTypes.DEXTERITY, heroDexterity, getAttributeRaceModifier(AttributeTypes.DEXTERITY));
        Attribute constitution = new Attribute(AttributeTypes.CONSTITUTION, heroConstitution, getAttributeRaceModifier(AttributeTypes.CONSTITUTION));
        Attribute intelligence = new Attribute(AttributeTypes.INTELLIGENCE, heroIntelligence, getAttributeRaceModifier(AttributeTypes.INTELLIGENCE));
        Attribute wisdom = new Attribute(AttributeTypes.WISDOM, heroWisdom, getAttributeRaceModifier(AttributeTypes.WISDOM));
        Attribute charisma = new Attribute(AttributeTypes.CHARISMA, heroCharisma, getAttributeRaceModifier(AttributeTypes.CHARISMA));

        return new Attributes(strength, dexterity, constitution, intelligence, wisdom, charisma);

    }

}
