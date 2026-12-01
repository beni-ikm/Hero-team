package runtime.lobby.domain;

import org.junit.jupiter.api.Test;
import runtime.lobby.domain.partOfLobby.LobbyId;
import runtime.lobby.domain.partOfLobby.LobbyStatus;
import runtime.lobby.domain.partOfLobby.PlayerId;

import java.util.List;

import static com.google.common.truth.Truth.assertThat;

class LobbyTest {

    private static final PlayerId ARIA = new PlayerId("p-7f3a");
    private static final PlayerId BRAM = new PlayerId("p-91bc");
    private static final PlayerId CORA = new PlayerId("p-c204");
    private static final PlayerId DUNN = new PlayerId("p-d555");

    private static Lobby lobbyWith(LobbyStatus status, PlayerId... members) {
        return new Lobby(new LobbyId("l-12"), members[0], List.of(members), status);
    }

    @Test
    void openLobbyWithAFreeSeat_isJoinable() {
        Lobby lobby = lobbyWith(LobbyStatus.open(), ARIA, BRAM);

        assertThat(lobby.isJoinable()).isTrue();
    }

    @Test
    void fullLobby_isNotJoinable() {
        Lobby lobby = lobbyWith(LobbyStatus.open(), ARIA, BRAM, CORA, DUNN);

        assertThat(lobby.isJoinable()).isFalse();
    }

    @Test
    void closedLobby_isNotJoinable() {
        Lobby lobby = lobbyWith(LobbyStatus.close(), ARIA);

        assertThat(lobby.isJoinable()).isFalse();
    }

    @Test
    void playerCount_countsEveryMemberOutOfFour() {
        Lobby lobby = lobbyWith(LobbyStatus.open(), ARIA, BRAM);

        assertThat(lobby.playerCount()).isEqualTo(2);
        assertThat(lobby.maxPlayers()).isEqualTo(4);
    }
}
