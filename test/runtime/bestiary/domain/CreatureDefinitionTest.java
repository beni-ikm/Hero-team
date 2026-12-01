package runtime.bestiary.domain;

import org.junit.jupiter.api.Test;
import runtime.bestiary.domain.exception.InvalidCreatureDefinitionException;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CreatureDefinitionTest {

    @Test
    void creatureWithoutHitPoints_isRefused() {
        assertThrows(InvalidCreatureDefinitionException.class, () -> new CreatureDefinition(
                new CreatureName("Fantôme"), 0, 12, 0, 10,
                new AttackDefinition("Toucher", 1, DamageDice.parse("1d4")),
                BehaviorType.RANDOM_HERO));
    }

    @Test
    void blankName_isRefused() {
        assertThrows(InvalidCreatureDefinitionException.class, () -> new CreatureName("  "));
    }

    @Test
    void spawnedCreature_startsWithFullHitPoints() {
        Creature goblin = CreatureFixtures.goblin().spawn("c-1", CreatureFixtures.ALWAYS_ONE);

        assertThat(goblin.getCurrentHitPoints()).isEqualTo(7);
        assertThat(goblin.getMaxHitPoints()).isEqualTo(7);
        assertThat(goblin.isKnockedOut()).isFalse();
    }

    @Test
    void creatureAtZeroHitPoints_isKnockedOut() {
        Creature goblin = CreatureFixtures.goblin().spawn("c-1", CreatureFixtures.ALWAYS_ONE);

        goblin.takeDamage(9);

        assertThat(goblin.getCurrentHitPoints()).isEqualTo(0);
        assertThat(goblin.isKnockedOut()).isTrue();
    }
}
