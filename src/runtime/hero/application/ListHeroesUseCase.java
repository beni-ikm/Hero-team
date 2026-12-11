package runtime.hero.application;

import jakarta.inject.Inject;
import runtime.hero.domain.HeroRepository;
import runtime.player.domain.PlayerId;

import java.util.List;

public class ListHeroesUseCase {

    private final HeroRepository heroRepository;
    private final HeroOutputMapper outputMapper;

    @Inject
    public ListHeroesUseCase(HeroRepository heroRepository, HeroOutputMapper outputMapper) {
        this.heroRepository = heroRepository;
        this.outputMapper = outputMapper;
    }

    public List<HeroSummaryOutput> execute(ListHeroesCommand command) {
        return heroRepository.findByPlayerId(new PlayerId(command.playerId())).stream()
                .map(outputMapper::toSummary)
                .toList();
    }
}
