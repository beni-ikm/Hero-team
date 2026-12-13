package runtime.hero.application;

import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import runtime.hero.application.port.HeroRepository;
import runtime.hero.application.port.UseItemCommand;
import runtime.hero.domain.Hero;
import runtime.hero.domain.LevelingPolicy;
import runtime.hero.domain.Name;
import runtime.hero.domain.exception.HeroNotFoundException;

final class HeroUseCasesSmokeTest {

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

    private static LevelingPolicy newPolicy() {
        try {
            Constructor<LevelingPolicy> ctor = LevelingPolicy.class.getDeclaredConstructor();
            ctor.setAccessible(true);
            return ctor.newInstance();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    public static void main(String[] args) {
        FakeHeroRepository repo = new FakeHeroRepository();
        LevelingPolicy policy = newPolicy();
        AttackHeroUseCase attack = new AttackHeroUseCase(repo, sides -> 10, policy);

        boolean threwNotFound = false;
        try {
            attack.execute(new AttackHeroCommand(
                    "p1", UUID.randomUUID().toString(), UUID.randomUUID().toString()));
        } catch (HeroNotFoundException expected) {
            threwNotFound = true;
        }
        if (!threwNotFound) {
            throw new AssertionError("Expected HeroNotFoundException");
        }

        Hero hero = new Hero(new Name("SmokeHero"));
        repo.save(hero);
        UseItemUseCase useItem = new UseItemUseCase(repo);
        try {
            useItem.execute(new UseItemCommand("p1", hero.uuid().toString(), "potion-hp"));
        } catch (RuntimeException ignored) {
            // Vérifie juste que le chemin d'exécution répond sans crash de linkage
        }
    }
}