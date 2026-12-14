package runtime.hero.application;

import org.junit.jupiter.api.Test;
import runtime.hero.domain.Hero;
import runtime.hero.domain.HeroFactory;
import runtime.hero.domain.equipment.Item;
import runtime.hero.domain.exception.HeroOutOfCombatException;
import runtime.hero.domain.exception.HeroNotFoundException;
import runtime.hero.domain.exception.ItemNotInInventoryException;
import runtime.hero.infrastructure.InMemoryHeroRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

    @Test
    void potionHealsWithinFourToTenHitPointsAndNeverAboveMaximum() {
        InMemoryHeroRepository repo = new InMemoryHeroRepository();
        Hero hero = savedHero(repo);
        hero.addToInventory(Item.HEALING_POTION);
        hero.takeDamage(4);

        UseItemResult result = new UseItemUseCase(repo, sides -> 1)
                .execute(new UseItemCommand("p1", "h-1", "healing-potion"));

        assertEquals(4, result.healed());
        assertTrue(result.hitPoints().current() <= result.hitPoints().max());
    }

    @Test
    void potionWithoutInventoryItemIsRefused() {
        InMemoryHeroRepository repo = new InMemoryHeroRepository();
        savedHero(repo);

        assertThrows(ItemNotInInventoryException.class,
                () -> new UseItemUseCase(repo)
                        .execute(new UseItemCommand("p1", "h-1", "healing-potion")));
    }

    @Test
    void defeatedHeroCannotUsePotion() {
        InMemoryHeroRepository repo = new InMemoryHeroRepository();
        Hero hero = savedHero(repo);
        hero.addToInventory(Item.HEALING_POTION);
        hero.takeDamage(100);
        repo.save(hero);

        assertThrows(HeroOutOfCombatException.class,
                () -> new UseItemUseCase(repo)
                        .execute(new UseItemCommand("p1", "h-1", "healing-potion")));
    }
}