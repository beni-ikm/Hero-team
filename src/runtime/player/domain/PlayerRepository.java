package runtime.player.domain;

import java.util.Optional;

public interface PlayerRepository {

    Optional<Player> findById(String playerId);

    Optional<Player> findByEmail(PlayerEmail email);

    void save(Player player);
}
