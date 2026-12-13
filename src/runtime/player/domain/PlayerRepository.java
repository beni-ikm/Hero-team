package runtime.player.domain;

import java.util.Optional;

public interface PlayerRepository {
    void save(Player player);
    Optional<Player> findById(String id);
    Optional<Player> findByEmail(String email);
    boolean existsByEmail(String email);
}