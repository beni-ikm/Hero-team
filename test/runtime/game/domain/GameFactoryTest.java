package runtime.game.domain;

import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;
import static runtime.game.domain.fixtures.LaunchedLobbyFixture.LOBBY_ID;
import static runtime.game.domain.fixtures.LaunchedLobbyFixture.aLaunchedLobby;

class GameFactoryTest {

    private final GameFactory factory = new GameFactory();

    @Test
    void create_fromLaunchedLobby_keepsTheLobby() {
        LaunchedLobby lobby = aLaunchedLobby();

        Game game = factory.create(lobby);

        assertThat(game.lobbyId()).isEqualTo(LOBBY_ID);
    }

    @Test
    void create_fromLaunchedLobby_formsThePartyWithTheSelectedHeroes() {
        LaunchedLobby lobby = aLaunchedLobby();

        Game game = factory.create(lobby);

        assertThat(game.party().members()).containsExactlyElementsIn(lobby.members());
    }

    @Test
    void create_twice_givesTwoDifferentGames() {
        LaunchedLobby lobby = aLaunchedLobby();

        Game first = factory.create(lobby);
        Game second = factory.create(lobby);

        assertThat(first).isNotEqualTo(second);
    }
}
