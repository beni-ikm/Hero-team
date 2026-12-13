package runtime.hero.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import runtime.hero.domain.HeroFactory;
import runtime.hero.domain.exception.HeroException;
import runtime.hero.infrastructure.InMemoryHeroRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static runtime.hero.domain.equipment.ItemCategory.WEAPON;

//H10
class AddItemToInventoryUseCaseTest {

    private CreateHeroUseCase createUseCase;
    private AddItemToInventoryUseCase addUseCase;
    private EquipItemUseCase equipUseCase;
    private GetHeroUseCase getUseCase;

    @BeforeEach
    void setUp() {
        InMemoryHeroRepository repository = new InMemoryHeroRepository();
        HeroOutputMapper mapper = new HeroOutputMapper();
        createUseCase = new CreateHeroUseCase(new HeroFactory(), repository, mapper);
        addUseCase = new AddItemToInventoryUseCase(repository, mapper);
        equipUseCase = new EquipItemUseCase(repository, mapper);
        getUseCase = new GetHeroUseCase(repository, mapper);
    }

    private HeroOutput createWarrior() {
        return createUseCase.execute(new CreateHeroCommand("p-1", "Thorin", "DWARF", "WARRIOR",
                15, 12, 14, 8, 10, 10));
    }

    private void assertRefused(String code, AddItemToInventoryCommand command) {
        HeroException error = assertThrows(HeroException.class, () -> addUseCase.execute(command));
        assertEquals(code, error.code());
    }

    @Test
    void unObjetAjouteApparaitDansL_inventaireSansEtreEquipe() {
        HeroOutput hero = createWarrior();

        HeroOutput sheet = addUseCase.execute(new AddItemToInventoryCommand("p-1", hero.id(), "HEALING_POTION"));

        assertEquals(List.of("LONGSWORD", "CHAIN_MAIL", "HEALING_POTION"), sheet.inventory());
        assertEquals(List.of("LONGSWORD", "CHAIN_MAIL"), sheet.equipped());
    }

    @Test
    void chaqueExemplaireCompteJusqu_aDixObjets() {
        HeroOutput hero = createWarrior();
        HeroOutput sheet = hero;
        for (int i = 0; i < 8; i++) {
            sheet = addUseCase.execute(new AddItemToInventoryCommand("p-1", hero.id(), "HEALING_POTION"));
        }

        assertEquals(10, sheet.inventory().size());
    }

    @Test
    void unObjetNePeutPasEtreAjouteSiL_inventaireEstPlein() {
        HeroOutput hero = createWarrior();
        for (int i = 0; i < 8; i++) {
            addUseCase.execute(new AddItemToInventoryCommand("p-1", hero.id(), "HEALING_POTION"));
        }

        assertRefused("INVENTORY_FULL", new AddItemToInventoryCommand("p-1", hero.id(), "DAGGER"));
        assertEquals(10, getUseCase.execute(new GetHeroCommand("p-1", hero.id())).inventory().size());
    }

    @Test
    void unHerosPeutPossederUnObjetQueSaClasseNePeutPasUtiliser() {
        HeroOutput hero = createWarrior();

        HeroOutput sheet = addUseCase.execute(new AddItemToInventoryCommand("p-1", hero.id(), "BOW"));

        assertEquals(List.of("LONGSWORD", "CHAIN_MAIL", "BOW"), sheet.inventory());
    }

    @Test
    void uneArmeAjouteePeutEnsuiteEtreEquipee() {
        HeroOutput hero = createWarrior();
        addUseCase.execute(new AddItemToInventoryCommand("p-1", hero.id(), "AXE"));

        HeroOutput sheet = equipUseCase.execute(new EquipItemCommand("p-1", hero.id(), WEAPON, "AXE"));

        assertEquals(List.of("AXE", "CHAIN_MAIL"), sheet.equipped());
    }

    @Test
    void unObjetInconnuEstRefuse() {
        HeroOutput hero = createWarrior();

        assertRefused("INVALID_REQUEST", new AddItemToInventoryCommand("p-1", hero.id(), "BANANA"));
    }

    @Test
    void onNePeutPasAjouterUnObjetAuHerosD_unAutreJoueur() {
        HeroOutput hero = createWarrior();

        assertRefused("FORBIDDEN", new AddItemToInventoryCommand("p-2", hero.id(), "HEALING_POTION"));
    }

    @Test
    void unHerosInexistantEstIntrouvable() {
        assertRefused("HERO_NOT_FOUND", new AddItemToInventoryCommand("p-1", "h-99", "HEALING_POTION"));
    }
}
