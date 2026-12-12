package runtime.hero.domain;

import runtime.player.domain.PlayerId;

import java.util.List;
import java.util.Optional;

public interface HeroRepository {
    Hero save(Hero hero);
    Optional<Hero> fetchById(HeroId id);
    boolean existsByNameIgnoreCase(String name);

    //H2
    List<Hero> findByPlayerId(PlayerId playerId);
    //H2

    String nextId();
}
