package runtime.game.domain;

import org.junit.jupiter.api.Test;
import runtime.game.domain.exception.InvalidPartySizeException;

import java.util.List;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static runtime.game.domain.fixtures.PartyMemberFixture.MAXIMUM_PARTY_SIZE;
import static runtime.game.domain.fixtures.PartyMemberFixture.MINIMUM_PARTY_SIZE;
import static runtime.game.domain.fixtures.PartyMemberFixture.partyMembers;

class PartyTest {

    @Test
    void party_belowMinimumSize_isRefused() {
        List<PartyMember> members = partyMembers(MINIMUM_PARTY_SIZE - 1);

        assertThrows(InvalidPartySizeException.class, () -> new Party(members));
    }

    @Test
    void party_atMinimumSize_isAccepted() {
        List<PartyMember> members = partyMembers(MINIMUM_PARTY_SIZE);

        Party party = new Party(members);

        assertThat(party.members()).containsExactlyElementsIn(members);
    }

    @Test
    void party_atMaximumSize_isAccepted() {
        List<PartyMember> members = partyMembers(MAXIMUM_PARTY_SIZE);

        Party party = new Party(members);

        assertThat(party.members()).containsExactlyElementsIn(members);
    }

    @Test
    void party_aboveMaximumSize_isRefused() {
        List<PartyMember> members = partyMembers(MAXIMUM_PARTY_SIZE + 1);

        assertThrows(InvalidPartySizeException.class, () -> new Party(members));
    }
}
