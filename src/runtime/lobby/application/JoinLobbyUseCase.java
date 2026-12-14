package runtime.lobby.application;

import runtime.lobby.domain.Lobby;
import runtime.lobby.domain.LobbyRepository;
import runtime.lobby.domain.exception.AlreadyInLobbyException;
import runtime.lobby.domain.partOfLobby.LobbyId;
import runtime.lobby.domain.partOfLobby.PlayerId;

import java.util.Objects;

public class JoinLobbyUseCase {

    private final LobbyRepository lobbyRepository;
    private final LobbyOutputMapper outputMapper;

    public JoinLobbyUseCase(LobbyRepository lobbyRepository, LobbyOutputMapper outputMapper) {
        this.lobbyRepository = Objects.requireNonNull(lobbyRepository);
        this.outputMapper = Objects.requireNonNull(outputMapper);
    }

    public synchronized LobbyOutput execute(JoinLobbyCommand command) {
        PlayerId playerId = new PlayerId(command.playerId());
        Lobby lobby = lobbyRepository.fetchById(new LobbyId(command.lobbyId()));

        ensureNotInAnotherOpenLobby(lobby, playerId);
        lobby.join(playerId);
        lobbyRepository.save(lobby);

        return outputMapper.toOutput(lobby);
    }

    private void ensureNotInAnotherOpenLobby(Lobby lobby, PlayerId playerId) {
        if (!lobby.hasMember(playerId) && lobbyRepository.existsOpenLobbyByMember(playerId)) {
            throw new AlreadyInLobbyException();
        }
    }
}
