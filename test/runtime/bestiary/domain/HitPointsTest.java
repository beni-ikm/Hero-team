package runtime.bestiary.domain;

import org.junit.jupiter.api.Test;
import runtime.bestiary.domain.exception.InvalidCreatureDefinitionException;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HitPointsTest {

    @Test
    void damage_neverGoesBelowZero() {
        HitPoints hitPoints = HitPoints.full(7).afterDamage(10);

        assertThat(hitPoints.current()).isEqualTo(0);
        assertThat(hitPoints.isDepleted()).isTrue();
    }

    @Test
    void healing_neverGoesAboveMaximum() {
        HitPoints hitPoints = new HitPoints(3, 7).afterHealing(10);

        assertThat(hitPoints.current()).isEqualTo(7);
    }

    @Test
    void currentAboveMaximum_isRefused() {
        assertThrows(InvalidCreatureDefinitionException.class, () -> new HitPoints(8, 7));
    }
}
