package runtime.game.infrastructure;

import runtime.game.domain.Game;
import runtime.game.domain.GameId;
import runtime.game.domain.GameRepository;
import runtime.game.domain.GameState;
import runtime.game.domain.exception.GameNotFoundException;
import runtime.lobby.domain.partOfLobby.HeroId;

import java.util.Map;
import java.util.Optional;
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

    @Override
    public Optional<Game> findActiveGameContaining(HeroId heroId) {
        return games.values().stream()
                .filter(model -> GameState.IN_PROGRESS.name().equals(model.state()))
                .filter(model -> model.party().stream()
                        .anyMatch(member -> member.heroId().equals(heroId.value())))
                .findFirst()
                .map(persistenceMapper::toDomain);
    }
}
