package runtime.game.infrastructure;

import runtime.game.domain.Game;
import runtime.game.domain.GameId;
import runtime.game.domain.GameRepository;
import runtime.game.domain.exception.GameNotFoundException;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryGameRepository implements GameRepository {

    private final Map<String, GamePersistenceModel> games = new ConcurrentHashMap<>();

    private final GamePersistenceMapper persistenceMapper;

    public InMemoryGameRepository(GamePersistenceMapper persistenceMapper) {
        this.persistenceMapper = persistenceMapper;
    }

    @Override
    public void save(Game game) {
        GamePersistenceModel model = persistenceMapper.toPersistence(game);
        games.put(model.id(), model);
    }

    @Override
    public Game fetchById(GameId id) {
        GamePersistenceModel model = games.get(id.value());
        if (model == null) {
            throw new GameNotFoundException(id);
        }
        return persistenceMapper.toDomain(model);
    }
}
