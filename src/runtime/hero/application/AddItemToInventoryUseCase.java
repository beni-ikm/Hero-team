package runtime.hero.application;

import jakarta.inject.Inject;
import runtime.hero.domain.Hero;
import runtime.hero.domain.HeroId;
import runtime.hero.domain.HeroRepository;
import runtime.hero.domain.equipment.Item;
import runtime.hero.domain.exception.HeroForbiddenException;
import runtime.hero.domain.exception.HeroNotFoundException;
import runtime.hero.domain.exception.UnknownHeroValueException;
import runtime.player.domain.PlayerId;

//H10
public class AddItemToInventoryUseCase {

    private final HeroRepository heroRepository;
    private final HeroOutputMapper outputMapper;

    @Inject
    public AddItemToInventoryUseCase(HeroRepository heroRepository, HeroOutputMapper outputMapper) {
        this.heroRepository = heroRepository;
        this.outputMapper = outputMapper;
    }

    public HeroOutput execute(AddItemToInventoryCommand command) {
        Hero hero = heroRepository.fetchById(new HeroId(command.heroId()))
                .orElseThrow(() -> new HeroNotFoundException(command.heroId()));

        if (!hero.isOwnedBy(new PlayerId(command.playerId()))) {
            throw new HeroForbiddenException();
        }

        hero.addToInventory(parseItem(command.item()));
        heroRepository.save(hero);
        return outputMapper.toOutput(hero);
    }

    private static Item parseItem(String value) {
        try {
            return Item.valueOf(value);
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new UnknownHeroValueException("item", value);
        }
    }
}
