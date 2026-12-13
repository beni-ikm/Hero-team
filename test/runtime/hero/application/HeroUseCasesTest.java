package runtime.hero.application;

import org.junit.jupiter.api.Test;
import runtime.hero.domain.Hero;
import runtime.hero.domain.HeroFactory;
import runtime.hero.domain.equipment.Item;
import runtime.hero.domain.exception.HeroNotFoundException;
import runtime.hero.infrastructure.InMemoryHeroRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HeroUseCasesTest {

    private Hero savedHero(InMemoryHeroRepository repo) {
        Hero hero = new HeroFactory().create(
                "h-1", "p1", "SmokeHero", "HUMAN", "WARRIOR",
                15, 12, 14, 8, 10, 10);
        repo.save(hero);
        return hero;
    }

    @Test
    void attackHeroThrowsWhenTargetNotFound() {
        InMemoryHeroRepository repo = new InMemoryHeroRepository();
        savedHero(repo);
        AttackHeroUseCase attack = new AttackHeroUseCase(repo, sides -> 10);

        assertThrows(
                HeroNotFoundException.class,
                () -> attack.execute(new AttackHeroCommand("p1", "h-1", "h-99")));
    }

    @Test
    void useItemExecutesForSavedHero() {
        InMemoryHeroRepository repo = new InMemoryHeroRepository();
        Hero hero = savedHero(repo);
        hero.addToInventory(Item.HEALING_POTION);
        hero.takeDamage(10);

        UseItemUseCase useItem = new UseItemUseCase(repo);
        UseItemCommand command = new UseItemCommand("p1", "h-1", "HEALING_POTION");

        UseItemResult result = useItem.execute(command);

        assertNotNull(result);
        assertEquals(10, result.healedAmount());
    }
}