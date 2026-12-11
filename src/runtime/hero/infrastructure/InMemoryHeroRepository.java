package runtime.hero.infrastructure;

import runtime.hero.domain.Hero;
import runtime.hero.domain.HeroId;
import runtime.hero.domain.HeroRepository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class InMemoryHeroRepository implements HeroRepository {

    private final Map<HeroId, Hero> heroes = new ConcurrentHashMap<>();
    private final AtomicInteger sequence = new AtomicInteger();

    @Override
    public Hero save(Hero hero) {
        heroes.put(hero.getId(), hero);
        return hero;
    }

    @Override
    public Optional<Hero> fetchById(HeroId id) {
        return Optional.ofNullable(heroes.get(id));
    }

    @Override
    public boolean existsByNameIgnoreCase(String name) {
        return heroes.values().stream()
                .anyMatch(hero -> hero.getName().getName().equalsIgnoreCase(name));
    }

    @Override
    public String nextId() {
        return "h-" + sequence.incrementAndGet();
    }

}
