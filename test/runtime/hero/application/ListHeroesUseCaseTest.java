package runtime.hero.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import runtime.hero.domain.HeroFactory;
import runtime.hero.infrastructure.InMemoryHeroRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ListHeroesUseCaseTest {

    private CreateHeroUseCase createUseCase;
    private ListHeroesUseCase listUseCase;

    @BeforeEach
    void setUp() {
        InMemoryHeroRepository repository = new InMemoryHeroRepository();
        HeroOutputMapper mapper = new HeroOutputMapper();
        createUseCase = new CreateHeroUseCase(new HeroFactory(), repository, mapper);
        listUseCase = new ListHeroesUseCase(repository, mapper);
    }

    private void create(String playerId, String name, String species, String heroClass) {
        createUseCase.execute(new CreateHeroCommand(playerId, name, species, heroClass, 10, 10, 10, 10, 10, 10));
    }

    @Test
    void laListeContientSeulementLesHerosDuJoueur() {
        create("p-1", "Thorin", "DWARF", "WARRIOR");
        create("p-2", "Legolas", "ELF", "RANGER");

        List<HeroSummaryOutput> heroes = listUseCase.execute(new ListHeroesCommand("p-1"));

        assertEquals(1, heroes.size());
        assertEquals("Thorin", heroes.get(0).name());
    }

    @Test
    void chaqueHerosMontreNomEspeceClasseEtNiveau() {
        create("p-1", "Thorin", "DWARF", "WARRIOR");

        HeroSummaryOutput hero = listUseCase.execute(new ListHeroesCommand("p-1")).get(0);

        assertEquals("h-1", hero.id());
        assertEquals("Thorin", hero.name());
        assertEquals("DWARF", hero.species());
        assertEquals("WARRIOR", hero.heroClass());
        assertEquals(1, hero.level());
    }

    @Test
    void lesHerosSontDuPlusAncienAuPlusRecent() {
        create("p-1", "Zed", "HUMAN", "WARRIOR");
        create("p-2", "Autre", "HUMAN", "WARRIOR");
        create("p-1", "Alice", "ELF", "RANGER");
        create("p-1", "Maya", "ORC", "WARRIOR");

        List<String> names = listUseCase.execute(new ListHeroesCommand("p-1")).stream()
                .map(HeroSummaryOutput::name).toList();

        assertEquals(List.of("Zed", "Alice", "Maya"), names);
    }

    @Test
    void unJoueurSansHerosObtientUneListeVide() {
        create("p-2", "Thorin", "DWARF", "WARRIOR");

        assertEquals(List.of(), listUseCase.execute(new ListHeroesCommand("p-1")));
    }
}