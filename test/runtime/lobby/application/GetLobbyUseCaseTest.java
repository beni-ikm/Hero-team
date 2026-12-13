package runtime.lobby.application;

import org.junit.jupiter.api.Test;
import runtime.lobby.domain.Lobby;
import runtime.lobby.domain.exception.LobbyNotFoundException;
import runtime.lobby.domain.partOfLobby.LobbyId;
import runtime.lobby.domain.partOfLobby.LobbyStatus;
import runtime.lobby.domain.partOfLobby.PlayerId;
import runtime.lobby.infrastructure.InMemoryLobbyRepository;
import runtime.lobby.infrastructure.LobbyPersistenceMapper;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GetLobbyUseCaseTest {

    private static final PlayerId ARIA = new PlayerId("p-7f3a");
    private static final PlayerId BRAM = new PlayerId("p-91bc");

    private final InMemoryLobbyRepository lobbyRepository =
            new InMemoryLobbyRepository(new LobbyPersistenceMapper());

    private final Map<PlayerId, String> pseudonyms = Map.of(ARIA, "Aria", BRAM, "Bram");

    private final GetLobbyUseCase useCase = new GetLobbyUseCase(
            lobbyRepository, new LobbyOutputMapper(playerId -> Optional.ofNullable(pseudonyms.get(playerId)), heroId -> Optional.empty()));

    @Test
    void existingLobby_showsHostStateAndEachMemberPseudonym() {
        lobbyRepository.save(new Lobby(new LobbyId("l-12"), ARIA, List.of(ARIA, BRAM), LobbyStatus.open()));

        LobbyOutput output = useCase.execute(new GetLobbyQuery("l-12"));

        assertThat(output.hostId()).isEqualTo("p-7f3a");
        assertThat(output.state()).isEqualTo("OPEN");
        assertThat(output.availableSeats()).isEqualTo(2);
        assertThat(output.players()).containsExactly(
                new LobbyOutput.PlayerOutput("p-7f3a", "Aria", null),
                new LobbyOutput.PlayerOutput("p-91bc", "Bram", null)
        ).inOrder();
    }

    @Test
    void unknownLobby_isRefused() {
        assertThrows(LobbyNotFoundException.class, () -> useCase.execute(new GetLobbyQuery("l-404")));
    }
}
