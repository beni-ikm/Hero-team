package runtime.game.application;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import runtime.game.domain.Game;
import runtime.game.domain.GameFactory;
import runtime.game.domain.GameRepository;
import runtime.game.domain.LaunchedLobby;
import runtime.game.domain.LobbyGateway;
import runtime.game.domain.LobbyId;
import runtime.game.domain.PlayerId;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static runtime.game.domain.fixtures.LaunchedLobbyFixture.LOBBY_ID;
import static runtime.game.domain.fixtures.LaunchedLobbyFixture.PARTY_SIZE;
import static runtime.game.domain.fixtures.LaunchedLobbyFixture.aLaunchedLobby;

class StartGameUseCaseTest {

    private static final PlayerId REQUESTER_ID = new PlayerId("p-7f3a");
    private static final RuntimeException LOBBY_REFUSES_TO_START = new RuntimeException();

    private final LobbyGateway lobbyGateway = mock(LobbyGateway.class);
    private final GameRepository gameRepository = mock(GameRepository.class);
    private final StartGameUseCase useCase = new StartGameUseCase(
            lobbyGateway, new GameFactory(), gameRepository, new GameOutputMapper());

    private final StartGameCommand command =
            new StartGameCommand(REQUESTER_ID.value(), LOBBY_ID.value());

    @Test
    void execute_lobbyLaunched_savesTheGameOfThatLobby() {
        LaunchedLobby lobby = aLaunchedLobby();
        when(lobbyGateway.launch(LOBBY_ID, REQUESTER_ID)).thenReturn(lobby);

        useCase.execute(command);

        ArgumentCaptor<Game> saved = ArgumentCaptor.forClass(Game.class);
        verify(gameRepository).save(saved.capture());
        assertThat(saved.getValue().lobbyId()).isEqualTo(LOBBY_ID);
    }

    @Test
    void execute_lobbyLaunched_returnsEverySelectedHero() {
        when(lobbyGateway.launch(LOBBY_ID, REQUESTER_ID)).thenReturn(aLaunchedLobby());

        GameOutput output = useCase.execute(command);

        assertThat(output.heroes()).hasSize(PARTY_SIZE);
    }

    @Test
    void execute_lobbyRefusesToStart_isRefusedAndNothingIsSaved() {
        when(lobbyGateway.launch(LOBBY_ID, REQUESTER_ID)).thenThrow(LOBBY_REFUSES_TO_START);

        assertThrows(RuntimeException.class, () -> useCase.execute(command));
        verify(gameRepository, never()).save(any(Game.class));
    }
}
