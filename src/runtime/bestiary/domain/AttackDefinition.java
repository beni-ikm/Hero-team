package runtime.bestiary.domain;

import runtime.bestiary.domain.exception.InvalidCreatureDefinitionException;

public record AttackDefinition(String name, int attackBonus, DamageDice damage) {
    public AttackDefinition {
        if (name == null || name.isBlank()) {
            throw new InvalidCreatureDefinitionException("Le name de l'attaque ne peut pas être vide.");
        }
        if (damage == null) {
            throw new InvalidCreatureDefinitionException("Les dégâts de l'attaque sont obligatoires.");
        }
    }

    public int damageDiceCount() {
        return damage.diceCount();
    }

    public int damageDiceFaces() {
        return damage.diceFaces();
    }

    public int flatDamageBonus() {
        return damage.flatBonus();
    }
}
