package runtime.hero.application;

import runtime.hero.domain.Hero;
import runtime.hero.domain.HeroId;
import runtime.hero.domain.HeroRepository;
import runtime.hero.domain.equipment.Item;
import runtime.hero.domain.exception.HeroException;
import runtime.hero.domain.exception.HeroForbiddenException;
import runtime.hero.domain.exception.HeroNotFoundException;
import runtime.player.domain.PlayerId;

public class UseItemUseCase {

    private static final int POTION_HEAL = 30;

    private final HeroRepository heroRepository;

    public UseItemUseCase(HeroRepository heroRepository) {
        this.heroRepository = heroRepository;
    }

    public UseItemResult execute(UseItemCommand command) {
        if (command.heroId() == null || command.heroId().isBlank()) {
            throw new HeroException(400, "INVALID_REQUEST", "heroId is required.");
        }
        if (command.itemId() == null || command.itemId().isBlank()) {
            throw new HeroException(400, "INVALID_REQUEST", "itemId is required.");
        }

        Hero hero = heroRepository.fetchById(new HeroId(command.heroId()))
                .orElseThrow(() -> new HeroNotFoundException(command.heroId()));

        if (!hero.isOwnedBy(new PlayerId(command.playerId()))) {
            throw new HeroForbiddenException();
        }
        if (!Item.HEALING_POTION.name().equals(command.itemId())) {
            throw new HeroException(409, "ITEM_NOT_USABLE", "Item cannot be used right now.");
        }

        int healed = hero.useHealingPotion(POTION_HEAL);
        heroRepository.save(hero);

        return new UseItemResult(
                hero.getId().value(),
                command.itemId(),
                healed,
                hero.getHitPoints().getCurrentHealth(),
                hero.getHitPoints().getMaxHealth());
    }
}