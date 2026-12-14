package runtime.game.application;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import runtime.game.domain.Game;
import runtime.game.application.port.HeroStatus;
import runtime.game.domain.GameFactory;
import runtime.game.domain.GameRepository;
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
import static runtime.lobby.domain.fixtures.LobbyBuilder.HOST;
import static runtime.lobby.domain.fixtures.LobbyBuilder.LOBBY_ID;
import static runtime.lobby.domain.fixtures.LobbyBuilder.aLobby;

class StartGameUseCaseTest {

    private final LobbyRepository lobbyRepository = mock(LobbyRepository.class);
    private final GameRepository gameRepository = mock(GameRepository.class);
    private final StartGameUseCase useCase = new StartGameUseCase(
            lobbyRepository, new GameFactory(), gameRepository,
            new GameOutputMapper(heroId -> new HeroStatus("Thorin", 1, 12, 12)));

    private final Lobby readyLobby = aLobby().withGuest().withHostReady().withGuestReady().build();

    @Test
    void execute_byTheHost_savesTheStartedLobbyAndTheNewGame() {
        when(lobbyRepository.fetchById(LOBBY_ID)).thenReturn(readyLobby);

        useCase.execute(new StartGameCommand(HOST.value(), LOBBY_ID.value()));

        verify(lobbyRepository).save(readyLobby);
        ArgumentCaptor<Game> savedGame = ArgumentCaptor.forClass(Game.class);
        verify(gameRepository).save(savedGame.capture());
        assertThat(savedGame.getValue().lobbyId()).isEqualTo(LOBBY_ID);
    }

    @Test
    void execute_byTheHost_returnsEverySelectedHero() {
        when(lobbyRepository.fetchById(LOBBY_ID)).thenReturn(readyLobby);

        GameOutput output = useCase.execute(new StartGameCommand(HOST.value(), LOBBY_ID.value()));

        assertThat(output.heroes()).hasSize(readyLobby.playerCount());
    }

    @Test
    void execute_byAPlayerWhoIsNotTheHost_isRefusedAndNothingIsSaved() {
        when(lobbyRepository.fetchById(LOBBY_ID)).thenReturn(readyLobby);

        assertThrows(NotHostException.class,
                () -> useCase.execute(new StartGameCommand(GUEST.value(), LOBBY_ID.value())));
        verify(lobbyRepository, never()).save(any(Lobby.class));
        verify(gameRepository, never()).save(any(Game.class));
    }
}
