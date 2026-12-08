package runtime.player.infrastructure;

import runtime.player.domain.Player;
import runtime.player.domain.PlayerRepository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryPlayerRepository implements PlayerRepository {

    private final Map<String, PlayerPersistenceModel> players = new ConcurrentHashMap<>();

    public PlayerPersistenceMapper persistenceMapper;

    public InMemoryPlayerRepository(PlayerPersistenceMapper persistenceMapper) {
        this.persistenceMapper = persistenceMapper;
    }

    @Override
    public void save(Player player) {
        PlayerPersistenceModel model = persistenceMapper.toPersistence(player);
        players.put(model.playerId(), model);
    }

    @Override
    public Optional<Player> findById(String playerId) {
        if (playerId == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(players.get(playerId))
                .map(persistenceMapper::toDomain);
    }

}
