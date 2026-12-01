package runtime.lobby.application;

import runtime.lobby.domain.Lobby;
import runtime.lobby.domain.LobbyRepository;
import runtime.lobby.domain.partOfLobby.LobbyId;
import runtime.lobby.domain.partOfLobby.PlayerId;

import java.util.List;
import java.util.Objects;

public class StartLobbyUseCase {

    private final LobbyRepository lobbyRepository;

    public StartLobbyUseCase(LobbyRepository lobbyRepository) {
        this.lobbyRepository = Objects.requireNonNull(lobbyRepository);
    }

    public synchronized StartedLobbyOutput execute(StartLobbyCommand command) {
        Lobby lobby = lobbyRepository.fetchById(new LobbyId(command.lobbyId()));

        lobby.start(new PlayerId(command.requesterId()));
        lobbyRepository.save(lobby);

        return new StartedLobbyOutput(lobby.id().value(), selectedHeroesOf(lobby));
    }

    private List<SelectedHeroOutput> selectedHeroesOf(Lobby lobby) {
        return lobby.selectedHeroes().entrySet().stream()
                .map(selection -> new SelectedHeroOutput(
                        selection.getKey().value(), selection.getValue().value()))
                .toList();
    }
}
