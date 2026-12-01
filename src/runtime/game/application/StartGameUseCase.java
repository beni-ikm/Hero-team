package runtime.game.application;

import runtime.game.domain.Game;
import runtime.game.domain.GameFactory;
import runtime.game.domain.GameRepository;
import runtime.game.domain.LaunchedLobby;
import runtime.game.domain.LobbyGateway;
import runtime.game.domain.LobbyId;
import runtime.game.domain.PlayerId;

import java.util.Objects;

public class StartGameUseCase {

    private final LobbyGateway lobbyGateway;
    private final GameFactory gameFactory;
    private final GameRepository gameRepository;
    private final GameOutputMapper outputMapper;

    public StartGameUseCase(
            LobbyGateway lobbyGateway,
            GameFactory gameFactory,
            GameRepository gameRepository,
            GameOutputMapper outputMapper) {
        this.lobbyGateway = Objects.requireNonNull(lobbyGateway);
        this.gameFactory = Objects.requireNonNull(gameFactory);
        this.gameRepository = Objects.requireNonNull(gameRepository);
        this.outputMapper = Objects.requireNonNull(outputMapper);
    }

    public GameOutput execute(StartGameCommand command) {
        LaunchedLobby lobby = lobbyGateway.launch(
                new LobbyId(command.lobbyId()), new PlayerId(command.requesterId()));

        Game game = gameFactory.create(lobby);
        gameRepository.save(game);

        return outputMapper.toOutput(game);
    }
}
