package runtime.hero.application;

import runtime.hero.domain.Hero;
import runtime.hero.domain.HeroId;
import runtime.hero.domain.HeroRepository;
import runtime.hero.domain.Dice;
import runtime.hero.domain.equipment.Item;
import runtime.hero.domain.exception.HeroOutOfCombatException;
import runtime.hero.domain.exception.HeroException;
import runtime.hero.domain.exception.HeroForbiddenException;
import runtime.hero.domain.exception.HeroNotFoundException;
import runtime.player.domain.PlayerId;

public class UseItemUseCase {

    private final HeroRepository heroRepository;
    private final Dice dice;

    public UseItemUseCase(HeroRepository heroRepository) {
        this(heroRepository, sides -> sides);
    }

    public UseItemUseCase(HeroRepository heroRepository, Dice dice) {
        this.heroRepository = heroRepository;
        this.dice = dice;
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
        Item item = Item.fromCatalogId(command.itemId());
        if (item != Item.HEALING_POTION) {
            throw new HeroException(422, "ITEM_NOT_USABLE", "This equipment cannot be used as a potion.");
        }

        if (hero.isDefeated()) {
            throw new HeroOutOfCombatException();
        }

        int healing = dice.roll(4) + dice.roll(4) + 2;
        int healed = hero.useHealingPotion(healing);
        heroRepository.save(hero);

        return new UseItemResult(
                item.catalogId(),
                healed,
                new UseItemResult.HitPoints(
                        hero.getHitPoints().getCurrentHealth(),
                        hero.getHitPoints().getMaxHealth()));
    }
}