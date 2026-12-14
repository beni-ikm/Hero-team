package runtime.lobby.application;

import org.junit.jupiter.api.Test;
import runtime.lobby.domain.Lobby;
import runtime.lobby.domain.partOfLobby.LobbyId;
import runtime.lobby.domain.partOfLobby.LobbyStatus;
import runtime.lobby.domain.partOfLobby.PlayerId;
import runtime.lobby.infrastructure.InMemoryLobbyRepository;
import runtime.lobby.infrastructure.LobbyPersistenceMapper;

import java.util.List;
import java.util.Optional;

import static com.google.common.truth.Truth.assertThat;

class ListJoinableLobbiesUseCaseTest {

    private final InMemoryLobbyRepository lobbyRepository =
            new InMemoryLobbyRepository(new LobbyPersistenceMapper());

    private final ListJoinableLobbiesUseCase useCase = new ListJoinableLobbiesUseCase(
            lobbyRepository, new LobbyOutputMapper(playerId -> Optional.empty(), heroId -> Optional.empty()));

    private static Lobby lobby(String id, LobbyStatus status, String... memberIds) {
        List<PlayerId> members = List.of(memberIds).stream().map(PlayerId::new).toList();
        return new Lobby(new LobbyId(id), members.getFirst(), members, status);
    }

    @Test
    void noLobby_givesAnEmptyList() {
        assertThat(useCase.execute()).isEmpty();
    }

    @Test
    void openLobbyWithAFreeSeat_isListedWithItsHostAndPlayerCount() {
        lobbyRepository.save(lobby("l-12", LobbyStatus.open(), "p-7f3a", "p-91bc"));

        assertThat(useCase.execute())
                .containsExactly(new LobbySummaryOutput("l-12", "p-7f3a", 2, 4));
    }

    @Test
    void fullOrClosedLobbies_areNotListed() {
        lobbyRepository.save(lobby("l-full", LobbyStatus.open(), "p-1", "p-2", "p-3", "p-4"));
        lobbyRepository.save(lobby("l-closed", LobbyStatus.close(), "p-5"));
        lobbyRepository.save(lobby("l-open", LobbyStatus.open(), "p-6"));

        assertThat(useCase.execute())
                .containsExactly(new LobbySummaryOutput("l-open", "p-6", 1, 4));
    }
}
