package runtime.lobby.application;

import runtime.lobby.domain.Lobby;
import runtime.lobby.domain.LobbyRepository;

import java.util.List;
import java.util.Objects;

public class ListJoinableLobbiesUseCase {

    private final LobbyRepository lobbyRepository;
    private final LobbyOutputMapper outputMapper;

    public ListJoinableLobbiesUseCase(LobbyRepository lobbyRepository, LobbyOutputMapper outputMapper) {
        this.lobbyRepository = Objects.requireNonNull(lobbyRepository);
        this.outputMapper = Objects.requireNonNull(outputMapper);
    }

    public List<LobbySummaryOutput> execute() {
        return lobbyRepository.findAll().stream()
                .filter(Lobby::isJoinable)
                .map(outputMapper::toSummary)
                .toList();
    }
}
