package runtime.lobby.domain;

import org.junit.jupiter.api.Test;
import runtime.lobby.domain.exception.AlreadyMemberException;
import runtime.lobby.domain.exception.GameAlreadyStartedException;
import runtime.lobby.domain.exception.LobbyClosedException;
import runtime.lobby.domain.exception.LobbyFullException;
import runtime.lobby.domain.partOfLobby.LobbyId;
import runtime.lobby.domain.partOfLobby.LobbyStatus;
import runtime.lobby.domain.partOfLobby.PlayerId;

import java.util.List;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LobbyTest {

    private static final PlayerId ARIA = new PlayerId("p-7f3a");
    private static final PlayerId BRAM = new PlayerId("p-91bc");
    private static final PlayerId CORA = new PlayerId("p-c204");
    private static final PlayerId DUNN = new PlayerId("p-d555");
    private static final PlayerId ELLA = new PlayerId("p-e666");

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

    @Test
    void join_openLobbyWithAFreeSeat_addsThePlayerAtTheEnd() {
        Lobby lobby = lobbyWith(LobbyStatus.open(), ARIA);

        lobby.join(BRAM);

        assertThat(lobby.members()).containsExactly(ARIA, BRAM).inOrder();
        assertThat(lobby.availableSeats()).isEqualTo(2);
    }

    @Test
    void join_fifthPlayer_isRefused() {
        Lobby lobby = lobbyWith(LobbyStatus.open(), ARIA, BRAM, CORA, DUNN);

        assertThrows(LobbyFullException.class, () -> lobby.join(ELLA));
        assertThat(lobby.playerCount()).isEqualTo(4);
    }

    @Test
    void join_lobbyThePlayerIsAlreadyIn_isRefused() {
        Lobby lobby = lobbyWith(LobbyStatus.open(), ARIA, BRAM);

        assertThrows(AlreadyMemberException.class, () -> lobby.join(BRAM));
    }

    @Test
    void join_lobbyWhoseGameHasStarted_isRefused() {
        Lobby lobby = lobbyWith(LobbyStatus.started(), ARIA);

        assertThrows(GameAlreadyStartedException.class, () -> lobby.join(BRAM));
    }

    @Test
    void join_closedLobby_isRefused() {
        Lobby lobby = lobbyWith(LobbyStatus.close(), ARIA);

        assertThrows(LobbyClosedException.class, () -> lobby.join(BRAM));
    }
}
