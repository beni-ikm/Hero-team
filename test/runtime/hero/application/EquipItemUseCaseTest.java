package runtime.hero.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import runtime.hero.domain.HeroFactory;
import runtime.hero.domain.exception.HeroException;
import runtime.hero.infrastructure.InMemoryHeroRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static runtime.hero.domain.equipment.ItemCategory.ARMOR;
import static runtime.hero.domain.equipment.ItemCategory.WEAPON;

//H7
class EquipItemUseCaseTest {

    private CreateHeroUseCase createUseCase;
    private EquipItemUseCase equipUseCase;
    private GetHeroUseCase getUseCase;

    @BeforeEach
    void setUp() {
        InMemoryHeroRepository repository = new InMemoryHeroRepository();
        HeroOutputMapper mapper = new HeroOutputMapper();
        createUseCase = new CreateHeroUseCase(new HeroFactory(), repository, mapper);
        equipUseCase = new EquipItemUseCase(repository, mapper);
        getUseCase = new GetHeroUseCase(repository, mapper);
    }

    private HeroOutput createWarrior() {
        return createUseCase.execute(new CreateHeroCommand("p-1", "Thorin", "DWARF", "WARRIOR",
                15, 12, 14, 8, 10, 10));
    }

    private HeroOutput createRanger() {
        return createUseCase.execute(new CreateHeroCommand("p-1", "Legolas", "ELF", "RANGER",
                10, 15, 12, 10, 12, 10));
    }

    private void assertRefused(String code, EquipItemCommand command) {
        HeroException error = assertThrows(HeroException.class, () -> equipUseCase.execute(command));
        assertEquals(code, error.code());
    }

    @Test
    void unHerosEquipeUneArmeQu_ilPossede() {
        HeroOutput hero = createWarrior();

        HeroOutput sheet = equipUseCase.execute(new EquipItemCommand("p-1", hero.id(), WEAPON, "LONGSWORD"));

        assertEquals(List.of("LONGSWORD", "CHAIN_MAIL"), sheet.equipped());
    }

    @Test
    void unHerosEquipeUneArmureQu_ilPossede() {
        HeroOutput hero = createRanger();

        HeroOutput sheet = equipUseCase.execute(new EquipItemCommand("p-1", hero.id(), ARMOR, "LEATHER_ARMOR"));

        assertEquals(List.of("BOW", "LEATHER_ARMOR"), sheet.equipped());
    }

    @Test
    void uneArmeQueSaClasseNePeutPasUtiliserEstRefusee() {
        HeroOutput hero = createWarrior();

        assertRefused("EQUIPMENT_NOT_ALLOWED", new EquipItemCommand("p-1", hero.id(), WEAPON, "BOW"));
    }

    @Test
    void uneArmureQueSaClasseNePeutPasPorterEstRefusee() {
        HeroOutput hero = createRanger();

        assertRefused("EQUIPMENT_NOT_ALLOWED", new EquipItemCommand("p-1", hero.id(), ARMOR, "CHAIN_MAIL"));
    }

    @Test
    void unObjetAbsentDeL_inventaireEstRefuse() {
        HeroOutput hero = createWarrior();

        assertRefused("ITEM_NOT_IN_INVENTORY", new EquipItemCommand("p-1", hero.id(), WEAPON, "AXE"));
    }

    @Test
    void uneArmureNePeutPasEtreEquipeeCommeArme() {
        HeroOutput hero = createWarrior();

        assertRefused("WRONG_EQUIPMENT_TYPE", new EquipItemCommand("p-1", hero.id(), WEAPON, "CHAIN_MAIL"));
    }

    @Test
    void unObjetInconnuEstRefuse() {
        HeroOutput hero = createWarrior();

        assertRefused("INVALID_REQUEST", new EquipItemCommand("p-1", hero.id(), WEAPON, "BANANA"));
    }

    @Test
    void onNePeutPasEquiperLeHerosD_unAutreJoueur() {
        HeroOutput hero = createWarrior();

        assertRefused("FORBIDDEN", new EquipItemCommand("p-2", hero.id(), WEAPON, "LONGSWORD"));
    }

    @Test
    void unHerosInexistantEstIntrouvable() {
        assertRefused("HERO_NOT_FOUND", new EquipItemCommand("p-1", "h-99", WEAPON, "LONGSWORD"));
    }

    @Test
    void unRefusNeChangePasL_equipement() {
        HeroOutput hero = createWarrior();
        assertRefused("EQUIPMENT_NOT_ALLOWED", new EquipItemCommand("p-1", hero.id(), WEAPON, "BOW"));

        HeroOutput sheet = getUseCase.execute(new GetHeroCommand("p-1", hero.id()));

        assertEquals(List.of("LONGSWORD", "CHAIN_MAIL"), sheet.equipped());
    }
}
