package runtime.bestiary.domain;

import runtime.combat.Combatant;
import runtime.dice.DiceRoller;

import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

final class CreatureFixtures {

    static final DiceRoller ALWAYS_ONE = faces -> 1;

    private CreatureFixtures() {}

    static CreatureDefinition goblin() {
        return new CreatureDefinition(
                new CreatureName("Gobelin"), 7, 12, 2, 50,
                new AttackDefinition("Dague rouillée", 3, DamageDice.parse("1d6 + 1")),
                BehaviorType.WEAKEST_HERO);
    }

    static CreatureDefinitionSource sourceOf(CreatureDefinition... definitions) {
        return () -> List.of(definitions);
    }

    static Combatant hero(int currentHitPoints) {
        Combatant hero = mock(Combatant.class);
        when(hero.isHero()).thenReturn(true);
        when(hero.isKnockedOut()).thenReturn(currentHitPoints == 0);
        when(hero.getCurrentHitPoints()).thenReturn(currentHitPoints);
        return hero;
    }

    static Combatant enemyCreature(int currentHitPoints) {
        Combatant creature = mock(Combatant.class);
        when(creature.isHero()).thenReturn(false);
        when(creature.getCurrentHitPoints()).thenReturn(currentHitPoints);
        return creature;
    }
}
