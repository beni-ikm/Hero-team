package runtime.lobby.infrastructure;

import runtime.hero.domain.HeroId;
import runtime.hero.domain.HeroRepository;
import runtime.lobby.application.port.HeroLookup;

import java.util.Objects;
import java.util.Optional;

public class HeroRepositoryHeroLookup implements HeroLookup {

    private final HeroRepository heroRepository;

    public HeroRepositoryHeroLookup(HeroRepository heroRepository) {
        this.heroRepository = Objects.requireNonNull(heroRepository);
    }

    @Override
    public Optional<HeroInfo> findById(String heroId) {
        return heroRepository.fetchById(new HeroId(heroId))
                .map(hero -> new HeroInfo(
                        hero.getId().value(),
                        hero.getPlayerId().value(),
                        hero.getName().getName()));
    }
}
