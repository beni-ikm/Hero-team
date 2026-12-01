package runtime.bestiary.domain;

import org.junit.jupiter.api.Test;
import runtime.bestiary.domain.exception.CreatureNotFoundException;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BestiaryTest {

    private final Bestiary bestiary = new Bestiary(
            CreatureFixtures.sourceOf(CreatureFixtures.goblin()), CreatureFixtures.ALWAYS_ONE);

    @Test
    void createCreature_usesTheDefinitionIgnoringCase() {
        Creature goblin = bestiary.createCreature("gobelin", "c-1");

        assertThat(goblin.getId()).isEqualTo("c-1");
        assertThat(goblin.getName()).isEqualTo("Gobelin");
        assertThat(goblin.getArmorClass()).isEqualTo(12);
        assertThat(goblin.getExperiencePoints()).isEqualTo(50);
    }

    @Test
    void twoCreaturesOfTheSameKind_areDistinctEntities() {
        assertThat(bestiary.createCreature("Gobelin")).isNotEqualTo(bestiary.createCreature("Gobelin"));
    }

    @Test
    void unknownCreature_isRefused() {
        assertThrows(CreatureNotFoundException.class, () -> bestiary.createCreature("Dragon"));
        assertThat(bestiary.contains("Dragon")).isFalse();
    }
}
