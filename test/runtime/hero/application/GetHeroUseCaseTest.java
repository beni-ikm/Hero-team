package runtime.hero.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import runtime.hero.domain.HeroFactory;
import runtime.hero.domain.exception.HeroException;
import runtime.hero.infrastructure.InMemoryHeroRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GetHeroUseCaseTest {

    private CreateHeroUseCase createUseCase;
    private GetHeroUseCase getUseCase;

    @BeforeEach
    void setUp() {
        InMemoryHeroRepository repository = new InMemoryHeroRepository();
        HeroOutputMapper mapper = new HeroOutputMapper();
        createUseCase = new CreateHeroUseCase(new HeroFactory(), repository, mapper);
        getUseCase = new GetHeroUseCase(repository, mapper);
    }

    private HeroOutput createThorin(String playerId) {
        return createUseCase.execute(new CreateHeroCommand(playerId, "Thorin", "DWARF", "WARRIOR",
                15, 12, 14, 8, 10, 10));
    }

    @Test
    void laFicheCompleteEstRenvoyeAuProprietaire() {
        HeroOutput created = createThorin("p-1");

        HeroOutput sheet = getUseCase.execute(new GetHeroCommand("p-1", created.id()));

        assertEquals("Thorin", sheet.name());
        assertEquals("DWARF", sheet.species());
        assertEquals("WARRIOR", sheet.heroClass());
        assertEquals(1, sheet.level());
        assertEquals(0, sheet.experience());
        assertEquals(16, sheet.constitution().score());
        assertEquals(3, sheet.constitution().modifier());
        assertEquals(15, sheet.currentHitPoints());
        assertEquals(15, sheet.maxHitPoints());
        assertEquals(List.of("LONGSWORD", "CHAIN_MAIL"), sheet.equipped());
        assertEquals(List.of("LONGSWORD", "CHAIN_MAIL"), sheet.inventory());
    }

    @Test
    void laFicheD_unAutreJoueurEstInterdite() {
        HeroOutput created = createThorin("p-1");

        HeroException error = assertThrows(HeroException.class,
                () -> getUseCase.execute(new GetHeroCommand("p-2", created.id())));

        assertEquals("FORBIDDEN", error.code());
    }

    @Test
    void unHerosInexistantEstIntrouvable() {
        HeroException error = assertThrows(HeroException.class,
                () -> getUseCase.execute(new GetHeroCommand("p-1", "h-99")));

        assertEquals("HERO_NOT_FOUND", error.code());
    }
}