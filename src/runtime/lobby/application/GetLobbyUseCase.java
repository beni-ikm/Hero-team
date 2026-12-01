package runtime.lobby.application;

import runtime.lobby.domain.Lobby;
import runtime.lobby.domain.LobbyRepository;
import runtime.lobby.domain.partOfLobby.LobbyId;

import java.util.Objects;

public class GetLobbyUseCase {

    private final LobbyRepository lobbyRepository;
    private final LobbyOutputMapper outputMapper;

    public GetLobbyUseCase(LobbyRepository lobbyRepository, LobbyOutputMapper outputMapper) {
        this.lobbyRepository = Objects.requireNonNull(lobbyRepository);
        this.outputMapper = Objects.requireNonNull(outputMapper);
    }

    public LobbyOutput execute(GetLobbyQuery query) {
        Lobby lobby = lobbyRepository.fetchById(new LobbyId(query.lobbyId()));
        return outputMapper.toOutput(lobby);
    }
}
