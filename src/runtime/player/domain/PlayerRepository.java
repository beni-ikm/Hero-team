package runtime.player.domain;

import java.util.Optional;

public interface PlayerRepository {
    void save(Player player);
    Optional<Player> findById(String id);
    Optional<Player> findByEmail(PlayerEmail email);
    boolean existsByEmail(String email);
    boolean existsByPseudonym(String pseudonym);
}