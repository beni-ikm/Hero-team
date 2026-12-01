package runtime.game.domain.fixtures;

import runtime.game.domain.HeroId;
import runtime.game.domain.PartyMember;
import runtime.game.domain.PlayerId;

import java.util.List;
import java.util.stream.IntStream;

public final class PartyMemberFixture {

    public static final int MINIMUM_PARTY_SIZE = 1;
    public static final int MAXIMUM_PARTY_SIZE = 4;

    private PartyMemberFixture() {}

    public static PartyMember aPartyMember(int number) {
        return new PartyMember(new HeroId("h-" + number), new PlayerId("p-" + number));
    }

    public static List<PartyMember> partyMembers(int count) {
        return IntStream.rangeClosed(1, count)
                .mapToObj(PartyMemberFixture::aPartyMember)
                .toList();
    }
}
