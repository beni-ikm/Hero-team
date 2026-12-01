package runtime.bestiary.domain;

import org.junit.jupiter.api.Test;
import runtime.combat.Combatant;

import java.util.List;

import static com.google.common.truth.Truth.assertThat;
import static runtime.bestiary.domain.CreatureFixtures.enemyCreature;
import static runtime.bestiary.domain.CreatureFixtures.hero;

class CreatureBehaviorTest {

    private final Combatant woundedHero = hero(3);
    private final Combatant healthyHero = hero(12);
    private final Combatant knockedOutHero = hero(0);
    private final Combatant otherCreature = enemyCreature(1);
    private final List<Combatant> participants = List.of(healthyHero, otherCreature, woundedHero, knockedOutHero);

    @Test
    void weakestHeroBehavior_targetsTheActiveHeroWithLowestHitPoints() {
        assertThat(new WeakestHeroBehavior().chooseTarget(participants)).hasValue(woundedHero);
    }

    @Test
    void strongestHeroBehavior_targetsTheActiveHeroWithHighestHitPoints() {
        assertThat(new StrongestHeroBehavior().chooseTarget(participants)).hasValue(healthyHero);
    }

    @Test
    void randomHeroBehavior_rollsADieWithOneFacePerActiveHero() {
        RandomHeroBehavior behavior = new RandomHeroBehavior(faces -> faces);

        assertThat(behavior.chooseTarget(participants)).hasValue(woundedHero);
    }

    @Test
    void randomHeroBehavior_neverTargetsAKnockedOutHeroOrACreature() {
        RandomHeroBehavior behavior = new RandomHeroBehavior(faces -> 1);

        assertThat(behavior.chooseTarget(participants)).hasValue(healthyHero);
    }

    @Test
    void noActiveHero_meansNoTarget() {
        assertThat(new WeakestHeroBehavior().chooseTarget(List.of(knockedOutHero, otherCreature))).isEmpty();
    }
}
