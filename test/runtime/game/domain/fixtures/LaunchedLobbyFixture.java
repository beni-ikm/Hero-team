package runtime.game.domain.fixtures;

import runtime.game.domain.LaunchedLobby;
import runtime.game.domain.LobbyId;

import static runtime.game.domain.fixtures.PartyMemberFixture.MAXIMUM_PARTY_SIZE;
import static runtime.game.domain.fixtures.PartyMemberFixture.partyMembers;

public final class LaunchedLobbyFixture {

    public static final LobbyId LOBBY_ID = new LobbyId("l-12");
    public static final int PARTY_SIZE = MAXIMUM_PARTY_SIZE;

    private LaunchedLobbyFixture() {}

    public static LaunchedLobby aLaunchedLobby() {
        return new LaunchedLobby(LOBBY_ID, partyMembers(PARTY_SIZE));
    }
}
