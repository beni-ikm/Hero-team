package runtime.hero.application;

import jakarta.inject.Inject;
import runtime.hero.domain.Hero;
import runtime.hero.domain.HeroId;
import runtime.hero.domain.HeroRepository;
import runtime.hero.domain.exception.HeroForbiddenException;
import runtime.hero.domain.exception.HeroNotFoundException;
import runtime.player.domain.PlayerId;

//H8
public class UnequipItemUseCase {

    private final HeroRepository heroRepository;
    private final HeroOutputMapper outputMapper;

    @Inject
    public UnequipItemUseCase(HeroRepository heroRepository, HeroOutputMapper outputMapper) {
        this.heroRepository = heroRepository;
        this.outputMapper = outputMapper;
    }

    public HeroOutput execute(UnequipItemCommand command) {
        Hero hero = heroRepository.fetchById(new HeroId(command.heroId()))
                .orElseThrow(() -> new HeroNotFoundException(command.heroId()));

        if (!hero.isOwnedBy(new PlayerId(command.playerId()))) {
            throw new HeroForbiddenException();
        }

        hero.unequip(command.slot());
        heroRepository.save(hero);
        return outputMapper.toOutput(hero);
    }
}
