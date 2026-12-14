package runtime.player.infrastructure;

import runtime.player.domain.Player;
import runtime.player.domain.PlayerEmail;
import runtime.player.domain.PlayerRepository;

import java.util.Map;
import java.util.Objects;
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
        return Optional.ofNullable(players.get(playerId)).map(persistenceMapper::toDomain);
    }

    @Override
    public Optional<Player> findByEmail(PlayerEmail email) {
        Objects.requireNonNull(email, "email must not be null");
        String normalized = email.value().trim();
        return players.values().stream()
                .filter(model -> model.email().equalsIgnoreCase(normalized))
                .findFirst()
                .map(persistenceMapper::toDomain);
    }

    @Override
    public boolean existsByEmail(String email) {
        return players.values().stream().anyMatch(model -> model.email().equalsIgnoreCase(email));
    }

    @Override
    public boolean existsByPseudonym(String pseudonym) {
        return players.values().stream().anyMatch(model -> model.pseudonym().equalsIgnoreCase(pseudonym));
    }

}
