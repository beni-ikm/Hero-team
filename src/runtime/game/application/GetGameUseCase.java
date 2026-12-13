package runtime.game.application;

import runtime.game.domain.Game;
import runtime.game.domain.GameId;
import runtime.game.domain.GameRepository;
import runtime.game.domain.exception.NotInGameException;
import runtime.lobby.domain.partOfLobby.PlayerId;

import java.util.Objects;

public class GetGameUseCase {

    private final GameRepository gameRepository;
    private final GameOutputMapper outputMapper;

    public GetGameUseCase(GameRepository gameRepository, GameOutputMapper outputMapper) {
        this.gameRepository = Objects.requireNonNull(gameRepository);
        this.outputMapper = Objects.requireNonNull(outputMapper);
    }

    public GameOutput execute(GetGameQuery query) {
        Game game = gameRepository.fetchById(new GameId(query.gameId()));
        if (!game.includesPlayer(new PlayerId(query.requesterId()))) {
            throw new NotInGameException();
        }
        return outputMapper.toOutput(game);
    }
}
