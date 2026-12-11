package runtime.hero.domain.abilities;

import runtime.hero.domain.exception.InvalidAbilityValueException;

public class Ability {

    private AbilityTypes type;
    private int rolledScore;
    private int score;
    private int modifier;
    private int temporaryModifier;

    public Ability(AbilityTypes type, int rolledScore, int speciesModifier) {

        this.type = type;

        if (!isValidAbilityValue(rolledScore)) {
            throw new InvalidAbilityValueException(type.toString());
        }

        this.rolledScore = rolledScore;
        this.score = applySpeciesBonus(speciesModifier);
        this.modifier = calculatedModifier();

    }

    public boolean isValidAbilityValue(int abilityValue) {
        return (abilityValue >= 3 && abilityValue <= 18);
    }

    public int applySpeciesBonus(int speciesModifier) {
        return Math.min((rolledScore + speciesModifier), 20);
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
