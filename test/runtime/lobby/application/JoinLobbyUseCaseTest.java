package runtime.lobby.application;

import org.junit.jupiter.api.Test;
import runtime.lobby.domain.Lobby;
import runtime.lobby.domain.exception.AlreadyInLobbyException;
import runtime.lobby.domain.exception.LobbyFullException;
import runtime.lobby.domain.exception.LobbyNotFoundException;
import runtime.lobby.domain.partOfLobby.LobbyId;
import runtime.lobby.domain.partOfLobby.LobbyStatus;
import runtime.lobby.domain.partOfLobby.PlayerId;
import runtime.lobby.infrastructure.InMemoryLobbyRepository;
import runtime.lobby.infrastructure.LobbyPersistenceMapper;

import java.util.List;
import java.util.Optional;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JoinLobbyUseCaseTest {

    private static final PlayerId ARIA = new PlayerId("p-7f3a");

    private final InMemoryLobbyRepository lobbyRepository =
            new InMemoryLobbyRepository(new LobbyPersistenceMapper());

    private final JoinLobbyUseCase useCase = new JoinLobbyUseCase(
            lobbyRepository, new LobbyOutputMapper(playerId -> Optional.empty(), heroId -> Optional.empty()));

    private void saveOpenLobby(String lobbyId, PlayerId host) {
        lobbyRepository.save(new Lobby(new LobbyId(lobbyId), host, List.of(host), LobbyStatus.open()));
    }

    @Test
    void joiningAnOpenLobby_isSavedAndReturnsTheUpdatedLobby() {
        saveOpenLobby("l-12", ARIA);

        LobbyOutput output = useCase.execute(new JoinLobbyCommand("p-91bc", "l-12"));

        assertThat(output.availableSeats()).isEqualTo(2);
        assertThat(lobbyRepository.fetchById(new LobbyId("l-12")).members())
                .containsExactly(ARIA, new PlayerId("p-91bc")).inOrder();
    }

    @Test
    void fifthPlayer_isRefused() {
        saveOpenLobby("l-12", ARIA);
        useCase.execute(new JoinLobbyCommand("p-2", "l-12"));
        useCase.execute(new JoinLobbyCommand("p-3", "l-12"));
        useCase.execute(new JoinLobbyCommand("p-4", "l-12"));

        assertThrows(LobbyFullException.class, () -> useCase.execute(new JoinLobbyCommand("p-5", "l-12")));
    }

    @Test
    void memberOfAnotherOpenLobby_isRefused() {
        saveOpenLobby("l-12", ARIA);
        saveOpenLobby("l-15", new PlayerId("p-c204"));

        assertThrows(AlreadyInLobbyException.class, () -> useCase.execute(new JoinLobbyCommand("p-c204", "l-12")));
    }

    @Test
    void unknownLobby_isRefused() {
        assertThrows(LobbyNotFoundException.class, () -> useCase.execute(new JoinLobbyCommand("p-91bc", "l-404")));
    }
}
