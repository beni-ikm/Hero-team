package runtime.hero.infrastructure;

import runtime.hero.domain.Hero;
import runtime.hero.domain.HeroId;
import runtime.hero.domain.HeroRepository;
import runtime.player.domain.PlayerId;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class InMemoryHeroRepository implements HeroRepository {

    private final Map<HeroId, Hero> heroes = new ConcurrentHashMap<>();
    private final AtomicInteger sequence = new AtomicInteger();

    @Override
    public synchronized Hero save(Hero hero) {
        heroes.put(hero.getId(), hero);
        return hero;
    }

    @Override
    public synchronized Optional<Hero> fetchById(HeroId id) {
        return Optional.ofNullable(heroes.get(id));
    }

    @Override
    public synchronized boolean existsByNameIgnoreCase(String name) {
        return heroes.values().stream()
                .anyMatch(hero -> hero.getName().getName().equalsIgnoreCase(name));
    }

    //H2
    @Override
    public synchronized List<Hero> findByPlayerId(PlayerId playerId) {
        List<Hero> result = new ArrayList<>();
        for (Hero hero : heroes.values()) {
            if (hero.isOwnedBy(playerId)) {
                result.add(hero);
            }
        }
        return result;
    }
    //H2

    @Override
    public String nextId() {
        return "h-" + sequence.incrementAndGet();
    }

}
