package runtime.hero.application;

import java.util.UUID;
import runtime.hero.application.port.HeroRepository;
import runtime.hero.application.port.UseItemCommand;
import runtime.hero.application.port.UseItemResult;
import runtime.hero.domain.Hero;
import runtime.hero.domain.exception.HeroException;
import runtime.hero.domain.exception.HeroForbiddenException;
import runtime.hero.domain.exception.HeroNotFoundException;

public class UseItemUseCase {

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

        Hero hero;
        try {
            hero = heroRepository.fetch(UUID.fromString(command.heroId()));
        } catch (IllegalArgumentException e) {
            throw new HeroException(400, "INVALID_REQUEST", "Invalid hero id.");
        }

        if (hero == null) {
            throw new HeroNotFoundException();
        }
        if (!hero.isOwnedBy(command.playerId())) {
            throw new HeroForbiddenException();
        }
        if (!hero.hasItem(command.itemId())) {
            throw new HeroException(409, "ITEM_NOT_IN_INVENTORY", "Item not found in hero inventory.");
        }

        int healed = hero.healWithItem(command.itemId(), 30);
        if (healed <= 0) {
            throw new HeroException(409, "ITEM_NOT_USABLE", "Item cannot be used right now.");
        }

        heroRepository.save(hero);

        return new UseItemResult(
                hero.uuid().toString(),
                command.itemId(),
                healed,
                hero.hp(),
                hero.maxHp()
        );
    }
}