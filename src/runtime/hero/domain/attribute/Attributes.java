package runtime.hero.domain.attribute;

public class Attributes {

    private Attribute strength;
    private Attribute dexterity;
    private Attribute constitution;
    private Attribute intelligence;
    private Attribute wisdom;
    private Attribute charisma;

    public Attribute getStrength () {
        return strength;
    }

    public Attribute getDexterity() {
        return dexterity;
    }

    public Attribute getConstitution() {
        return constitution;
    }

    public Attribute getIntelligence() {
        return intelligence;
    }

    public Attribute getWisdom() {
        return wisdom;
    }

    public Attribute getCharisma() {
        return charisma;
    }

    public Attributes (Attribute strength, Attribute dexterity, Attribute constitution,
                       Attribute intelligence, Attribute wisdom, Attribute charisma) {
        this.strength = strength;
        this.dexterity = dexterity;
        this.constitution = constitution;
        this.intelligence = intelligence;
        this.wisdom = wisdom;
        this.charisma = charisma;
    }
}
