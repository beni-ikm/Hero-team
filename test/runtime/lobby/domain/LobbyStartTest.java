package runtime.lobby.domain;

import org.junit.jupiter.api.Test;
import runtime.lobby.domain.exception.GameAlreadyStartedException;
import runtime.lobby.domain.exception.LobbyClosedException;
import runtime.lobby.domain.exception.NotEnoughPlayersException;
import runtime.lobby.domain.exception.NotHostException;
import runtime.lobby.domain.exception.PlayersNotReadyException;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static runtime.lobby.domain.fixtures.LobbyBuilder.GUEST;
import static runtime.lobby.domain.fixtures.LobbyBuilder.GUEST_HERO;
import static runtime.lobby.domain.fixtures.LobbyBuilder.HOST;
import static runtime.lobby.domain.fixtures.LobbyBuilder.HOST_HERO;
import static runtime.lobby.domain.fixtures.LobbyBuilder.aLobby;

class LobbyStartTest {

    @Test
    void start_byTheHostWhenEveryoneIsReady_startsTheLobby() {
        Lobby lobby = aLobby().withGuest().withHostReady().withGuestReady().build();

        lobby.start(HOST);

        assertThat(lobby.status().isStarted()).isTrue();
    }

    @Test
    void start_withOnlyTheHost_isRefusedAndTheLobbyStaysOpen() {
        Lobby lobby = aLobby().withHostReady().build();

        assertThrows(NotEnoughPlayersException.class, () -> lobby.start(HOST));

        assertThat(lobby.status().isOpen()).isTrue();
    }

    @Test
    void start_byAPlayerWhoIsNotTheHost_isRefused() {
        Lobby lobby = aLobby().withGuest().withHostReady().withGuestReady().build();

        assertThrows(NotHostException.class, () -> lobby.start(GUEST));
    }

    @Test
    void start_whenAMemberHasNoHero_isRefused() {
        Lobby lobby = aLobby().withGuest().withHostReady().build();

        assertThrows(PlayersNotReadyException.class, () -> lobby.start(HOST));
    }

    @Test
    void start_refused_leavesTheLobbyOpen() {
        Lobby lobby = aLobby().withGuest().withHostReady().build();

        assertThrows(PlayersNotReadyException.class, () -> lobby.start(HOST));

        assertThat(lobby.isOpen()).isTrue();
    }

    @Test
    void start_alreadyStarted_isRefused() {
        Lobby lobby = aLobby().withHostReady().started().build();

        assertThrows(GameAlreadyStartedException.class, () -> lobby.start(HOST));
    }

    @Test
    void start_closedLobby_isRefused() {
        Lobby lobby = aLobby().withHostReady().closed().build();

        assertThrows(LobbyClosedException.class, () -> lobby.start(HOST));
    }

    @Test
    void selectedHeroes_areGivenInJoinOrder() {
        Lobby lobby = aLobby().withGuest().withGuestReady().withHostReady().build();

        assertThat(lobby.selectedHeroes().values()).containsExactly(HOST_HERO, GUEST_HERO).inOrder();
    }
}
