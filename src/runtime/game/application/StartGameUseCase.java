package runtime.game.application;

import runtime.game.domain.Game;
import runtime.game.domain.GameFactory;
import runtime.game.domain.GameRepository;
import runtime.lobby.domain.Lobby;
import runtime.lobby.domain.LobbyRepository;
import runtime.lobby.domain.partOfLobby.LobbyId;
import runtime.lobby.domain.partOfLobby.PlayerId;

import java.util.Objects;

public class StartGameUseCase {

    private final LobbyRepository lobbyRepository;
    private final GameFactory gameFactory;
    private final GameRepository gameRepository;
    private final GameOutputMapper outputMapper;

    public StartGameUseCase(
            LobbyRepository lobbyRepository,
            GameFactory gameFactory,
            GameRepository gameRepository,
            GameOutputMapper outputMapper) {
        this.lobbyRepository = Objects.requireNonNull(lobbyRepository);
        this.gameFactory = Objects.requireNonNull(gameFactory);
        this.gameRepository = Objects.requireNonNull(gameRepository);
        this.outputMapper = Objects.requireNonNull(outputMapper);
    }

    public synchronized GameOutput execute(StartGameCommand command) {
        Lobby lobby = lobbyRepository.fetchById(new LobbyId(command.lobbyId()));

        lobby.start(new PlayerId(command.requesterId()));
        Game game = gameFactory.create(lobby);

        lobbyRepository.save(lobby);
        gameRepository.save(game);

        return outputMapper.toOutput(game);
    }
}
