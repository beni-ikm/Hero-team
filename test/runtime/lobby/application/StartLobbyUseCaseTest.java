package runtime.lobby.application;

import org.junit.jupiter.api.Test;
import runtime.lobby.domain.Lobby;
import runtime.lobby.domain.LobbyRepository;
import runtime.lobby.domain.exception.NotHostException;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static runtime.lobby.domain.fixtures.LobbyBuilder.GUEST;
import static runtime.lobby.domain.fixtures.LobbyBuilder.GUEST_HERO;
import static runtime.lobby.domain.fixtures.LobbyBuilder.HOST;
import static runtime.lobby.domain.fixtures.LobbyBuilder.HOST_HERO;
import static runtime.lobby.domain.fixtures.LobbyBuilder.LOBBY_ID;
import static runtime.lobby.domain.fixtures.LobbyBuilder.aLobby;

class StartLobbyUseCaseTest {

    private final LobbyRepository lobbyRepository = mock(LobbyRepository.class);
    private final StartLobbyUseCase useCase = new StartLobbyUseCase(lobbyRepository);

    @Test
    void execute_byTheHostWhenEveryoneIsReady_savesTheStartedLobby() {
        Lobby lobby = aLobby().withGuest().withHostReady().withGuestReady().build();
        when(lobbyRepository.fetchById(LOBBY_ID)).thenReturn(lobby);

        useCase.execute(new StartLobbyCommand(HOST.value(), LOBBY_ID.value()));

        verify(lobbyRepository).save(lobby);
        assertThat(lobby.status().isStarted()).isTrue();
    }

    @Test
    void execute_byTheHostWhenEveryoneIsReady_returnsTheSelectedHeroes() {
        Lobby lobby = aLobby().withGuest().withHostReady().withGuestReady().build();
        when(lobbyRepository.fetchById(LOBBY_ID)).thenReturn(lobby);

        StartedLobbyOutput output =
                useCase.execute(new StartLobbyCommand(HOST.value(), LOBBY_ID.value()));

        assertThat(output.selectedHeroes()).containsExactly(
                new SelectedHeroOutput(HOST.value(), HOST_HERO.value()),
                new SelectedHeroOutput(GUEST.value(), GUEST_HERO.value())).inOrder();
    }

    @Test
    void execute_byAPlayerWhoIsNotTheHost_isRefusedAndNothingIsSaved() {
        Lobby lobby = aLobby().withGuest().withHostReady().withGuestReady().build();
        when(lobbyRepository.fetchById(LOBBY_ID)).thenReturn(lobby);

        assertThrows(NotHostException.class,
                () -> useCase.execute(new StartLobbyCommand(GUEST.value(), LOBBY_ID.value())));
        verify(lobbyRepository, never()).save(any(Lobby.class));
    }
}
