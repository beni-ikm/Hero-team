package runtime.game.domain;

import org.junit.jupiter.api.Test;
import runtime.lobby.domain.Lobby;

import static com.google.common.truth.Truth.assertThat;
import static runtime.lobby.domain.fixtures.LobbyBuilder.GUEST;
import static runtime.lobby.domain.fixtures.LobbyBuilder.GUEST_HERO;
import static runtime.lobby.domain.fixtures.LobbyBuilder.HOST;
import static runtime.lobby.domain.fixtures.LobbyBuilder.HOST_HERO;
import static runtime.lobby.domain.fixtures.LobbyBuilder.LOBBY_ID;
import static runtime.lobby.domain.fixtures.LobbyBuilder.aLobby;

class GameFactoryTest {

    private final GameFactory factory = new GameFactory();
    private final Lobby startedLobby =
            aLobby().withGuest().withHostReady().withGuestReady().started().build();

    @Test
    void create_fromStartedLobby_keepsTheLobby() {
        Game game = factory.create(startedLobby);

        assertThat(game.lobbyId()).isEqualTo(LOBBY_ID);
    }

    @Test
    void create_fromStartedLobby_formsThePartyWithTheSelectedHeroes() {
        Game game = factory.create(startedLobby);

        assertThat(game.party().members()).containsExactly(
                new PartyMember(HOST_HERO, HOST),
                new PartyMember(GUEST_HERO, GUEST)).inOrder();
    }

    @Test
    void create_twice_givesTwoDifferentGames() {
        Game first = factory.create(startedLobby);
        Game second = factory.create(startedLobby);

        assertThat(first).isNotEqualTo(second);
    }
}
