package runtime.hero.application;

import org.junit.jupiter.api.Test;
import runtime.hero.domain.HeroRepository;
import runtime.hero.domain.Hero;
import runtime.hero.domain.LevelingPolicy;
import runtime.hero.domain.exception.HeroNotFoundException;
import runtime.hero.domain.name.Name;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HeroUseCasesTest {

    static final class FakeHeroRepository implements HeroRepository {
        private final Map<UUID, Hero> store = new HashMap<>();

        @Override
        public void save(Hero hero) {
            store.put(hero.uuid(), hero);
        }

        @Override
        public Hero fetch(UUID uuid) {
            return store.get(uuid);
        }

        @Override
        public boolean isNameTaken(String name) {
            return false;
        }
    }

    @Test
    void attackHeroThrowsWhenTargetNotFound() {
        FakeHeroRepository repo = new FakeHeroRepository();
        AttackHeroUseCase attack = new AttackHeroUseCase(repo, sides -> 10, new LevelingPolicy());

        assertThrows(
                HeroNotFoundException.class,
                () -> attack.execute(new AttackHeroCommand(
                        "p1", UUID.randomUUID().toString(), UUID.randomUUID().toString())));
    }

    @Test
    void useItemExecutesForSavedHero() {
        FakeHeroRepository repo = new FakeHeroRepository();
        Hero hero = new Hero(new Name("SmokeHero"));
        assertNotNull(hero.uuid());
        repo.save(hero);

        UseItemUseCase useItem = new UseItemUseCase(repo);
        UseItemCommand command = new UseItemCommand("p1", hero.uuid().toString(), "potion-hp");

        // Adapte l'assertion si UseItemUseCase lève une exception métier précise (ex. ItemNotFoundException)
        assertNotNull(useItem.execute(command));
    }
}