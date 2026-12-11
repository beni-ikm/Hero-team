package runtime.hero.domain;

import java.util.Optional;

public interface HeroRepository {
    Hero save(Hero hero);
    Optional<Hero> fetchById(HeroId id);
    boolean existsByNameIgnoreCase(String name);
    String nextId();
}
