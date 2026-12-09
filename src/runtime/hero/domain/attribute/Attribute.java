package runtime.hero.domain.attribute;

import runtime.hero.domain.exception.InvalidAttributeValueException;

public class Attribute {

    private AttributeTypes type;
    private int rolledScore;
    private int score;
    private int modifier;
    private int temporaryModifier;

    public Attribute(AttributeTypes type, int rolledScore, int racialModifier) {

        this.type = type;

        if (!isValidAttributeValue(rolledScore)) {
            throw new InvalidAttributeValueException(type.toString());
        }

        this.score = score;
        this.modifier = calculatedModifier();

    }

    public boolean isValidAttributeValue (int attributeValue) {
        return (attributeValue >= 3 && attributeValue <= 18);
    }

    public int applyRacialBonus (int racialModifier) {
        return Math.min((rolledScore + racialModifier), 20);
    }

    public int calculatedModifier () {
        return Math.floorDiv((score - 10), 2);
    }

    public void applyBonus (int temporaryModifier) {
        this.temporaryModifier = temporaryModifier;
        score = Math.min((score + temporaryModifier), 20);
        modifier = calculatedModifier();
    }

    public void applyMalus (int temporaryModifier) {
        this.temporaryModifier = temporaryModifier;
        score = Math.max((score - temporaryModifier), 0);
        modifier = calculatedModifier();
    }

    public int getScore () {
        return score;
    }

    public int getModifier () {
        return modifier;
    }

}
