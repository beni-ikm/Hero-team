package runtime.game.infrastructure;

import runtime.game.application.port.GameHeroes;
import runtime.game.application.port.HeroStatus;
import runtime.hero.domain.Hero;
import runtime.hero.domain.HeroRepository;
import runtime.lobby.domain.partOfLobby.HeroId;

import java.util.Objects;

public class HeroRepositoryGameHeroes implements GameHeroes {

    private final HeroRepository heroRepository;

    public HeroRepositoryGameHeroes(HeroRepository heroRepository) {
        this.heroRepository = Objects.requireNonNull(heroRepository);
    }

    @Override
    public HeroStatus statusOf(HeroId heroId) {
        Hero hero = heroRepository.fetchById(new runtime.hero.domain.HeroId(heroId.value())).orElseThrow();
        return new HeroStatus(
                hero.getName().getName(),
                hero.getLevel().getLevel(),
                hero.getHitPoints().getCurrentHealth(),
                hero.getHitPoints().getMaxHealth());
    }
}
