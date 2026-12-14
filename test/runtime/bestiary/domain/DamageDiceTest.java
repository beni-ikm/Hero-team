package runtime.bestiary.domain;

import org.junit.jupiter.api.Test;
import runtime.bestiary.domain.exception.InvalidCreatureDefinitionException;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DamageDiceTest {

    @Test
    void parse_readsDiceCountFacesAndFlatBonus() {
        assertThat(DamageDice.parse("2d6 + 3")).isEqualTo(new DamageDice(2, 6, 3));
        assertThat(DamageDice.parse("1d8-1")).isEqualTo(new DamageDice(1, 8, -1));
        assertThat(DamageDice.parse("1d4")).isEqualTo(new DamageDice(1, 4, 0));
    }

    @Test
    void parse_malformedExpression_isRefused() {
        assertThrows(InvalidCreatureDefinitionException.class, () -> DamageDice.parse("d6 + 1"));
    }

    @Test
    void criticalHit_doublesTheDiceButNotTheFlatBonus() {
        assertThat(DamageDice.parse("1d8 + 3").forCriticalHit()).isEqualTo(new DamageDice(2, 8, 3));
    }

    @Test
    void zeroDice_isRefused() {
        assertThrows(InvalidCreatureDefinitionException.class, () -> new DamageDice(0, 6, 1));
    }
}
