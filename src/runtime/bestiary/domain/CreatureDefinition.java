package runtime.bestiary.domain;

import runtime.dice.DiceRoller;

import runtime.bestiary.domain.exception.InvalidCreatureDefinitionException;

public record CreatureDefinition(
    CreatureName name,
    int maxHitPoints,
    int armorClass,
    int initiativeBonus,
    int experiencePoints,
    AttackDefinition attack,
    BehaviorType behaviorType
) {
    public CreatureDefinition {
        if (name == null) {
            throw new InvalidCreatureDefinitionException("Le name de la créature est obligatoire.");
        }
        if (maxHitPoints <= 0) {
            throw new InvalidCreatureDefinitionException("Les points de vie doivent être supérieurs à zéro.");
        }
        if (armorClass < 0) {
            throw new InvalidCreatureDefinitionException("La classe d'armure ne peut pas être négative.");
        }
        if (experiencePoints < 0) {
            throw new InvalidCreatureDefinitionException("L'expérience ne peut pas être négative.");
        }
        if (attack == null) {
            throw new InvalidCreatureDefinitionException("L'attaque de la créature est obligatoire.");
        }
        if (behaviorType == null) {
            throw new InvalidCreatureDefinitionException("Le type de comportement est obligatoire.");
        }
    }

    public Creature spawn(String id, DiceRoller dice) {
        return new Creature(id, this, behaviorType.createBehavior(dice));
    }
}
