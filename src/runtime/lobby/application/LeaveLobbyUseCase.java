package runtime.lobby.application;

import jakarta.inject.Inject;
import runtime.lobby.domain.Lobby;
import runtime.lobby.domain.LobbyRepository;
import runtime.lobby.domain.partOfLobby.LobbyId;
import runtime.lobby.domain.partOfLobby.PlayerId;
import runtime.shared.api.ApiException;

import java.util.Objects;

public class LeaveLobbyUseCase {

    private final LobbyRepository lobbyRepository;

    @Inject
    public LeaveLobbyUseCase(LobbyRepository lobbyRepository) {
        this.lobbyRepository = Objects.requireNonNull(lobbyRepository);
    }

    public void execute(LeaveLobbyCommand command) {
        if (!command.requesterPlayerId().equals(command.targetPlayerId())) {
            throw new ApiException(403, "FORBIDDEN", "You can only remove yourself from a lobby.");
        }

        Lobby lobby = lobbyRepository.fetchById(new LobbyId(command.lobbyId()));
        PlayerId target = new PlayerId(command.targetPlayerId());
        if (!lobby.hasMember(target)) {
            throw new ApiException(404, "PLAYER_NOT_IN_LOBBY", "Player is not a member of this lobby.");
        }

        lobby.leave(target);
        lobbyRepository.save(lobby);
    }
}