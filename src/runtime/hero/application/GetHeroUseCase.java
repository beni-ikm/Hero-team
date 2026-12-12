package runtime.hero.application;

import jakarta.inject.Inject;
import runtime.hero.domain.Hero;
import runtime.hero.domain.HeroId;
import runtime.hero.domain.HeroRepository;
import runtime.hero.domain.exception.HeroForbiddenException;
import runtime.hero.domain.exception.HeroNotFoundException;
import runtime.player.domain.PlayerId;

public class GetHeroUseCase {

    private final HeroRepository heroRepository;
    private final HeroOutputMapper outputMapper;

    @Inject
    public GetHeroUseCase(HeroRepository heroRepository, HeroOutputMapper outputMapper) {
        this.heroRepository = heroRepository;
        this.outputMapper = outputMapper;
    }

    public HeroOutput execute(GetHeroCommand command) {
        Hero hero = heroRepository.fetchById(new HeroId(command.heroId()))
                .orElseThrow(() -> new HeroNotFoundException(command.heroId()));

        if (!hero.isOwnedBy(new PlayerId(command.playerId()))) {
            throw new HeroForbiddenException();
        }
        return outputMapper.toOutput(hero);
    }

}
