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

//H8
class UnequipItemUseCaseTest {

    private CreateHeroUseCase createUseCase;
    private UnequipItemUseCase unequipUseCase;
    private EquipItemUseCase equipUseCase;

    @BeforeEach
    void setUp() {
        InMemoryHeroRepository repository = new InMemoryHeroRepository();
        HeroOutputMapper mapper = new HeroOutputMapper();
        createUseCase = new CreateHeroUseCase(new HeroFactory(), repository, mapper);
        unequipUseCase = new UnequipItemUseCase(repository, mapper);
        equipUseCase = new EquipItemUseCase(repository, mapper);
    }

    private HeroOutput createWarrior() {
        return createUseCase.execute(new CreateHeroCommand("p-1", "Thorin", "DWARF", "WARRIOR",
                15, 12, 14, 8, 10, 10));
    }

    private void assertRefused(String code, UnequipItemCommand command) {
        HeroException error = assertThrows(HeroException.class, () -> unequipUseCase.execute(command));
        assertEquals(code, error.code());
    }

    @Test
    void retirerL_armeLaisseL_armureEtGardeL_armeDansL_inventaire() {
        HeroOutput hero = createWarrior();

        HeroOutput sheet = unequipUseCase.execute(new UnequipItemCommand("p-1", hero.id(), WEAPON));

        assertEquals(List.of("CHAIN_MAIL"), sheet.equipped());
        assertEquals(List.of("LONGSWORD", "CHAIN_MAIL"), sheet.inventory());
    }

    @Test
    void retirerL_armureLaisseL_arme() {
        HeroOutput hero = createWarrior();

        HeroOutput sheet = unequipUseCase.execute(new UnequipItemCommand("p-1", hero.id(), ARMOR));

        assertEquals(List.of("LONGSWORD"), sheet.equipped());
    }

    @Test
    void onNePeutPasRetirerUneArmeQuandAucuneN_estEquipee() {
        HeroOutput hero = createWarrior();
        unequipUseCase.execute(new UnequipItemCommand("p-1", hero.id(), WEAPON));

        assertRefused("NOTHING_EQUIPPED", new UnequipItemCommand("p-1", hero.id(), WEAPON));
    }

    @Test
    void onPeutReequiperUneArmeRetiree() {
        HeroOutput hero = createWarrior();
        unequipUseCase.execute(new UnequipItemCommand("p-1", hero.id(), WEAPON));

        HeroOutput sheet = equipUseCase.execute(new EquipItemCommand("p-1", hero.id(), WEAPON, "LONGSWORD"));

        assertEquals(List.of("LONGSWORD", "CHAIN_MAIL"), sheet.equipped());
    }

    @Test
    void onNePeutPasRetirerL_equipementDuHerosD_unAutreJoueur() {
        HeroOutput hero = createWarrior();

        assertRefused("FORBIDDEN", new UnequipItemCommand("p-2", hero.id(), WEAPON));
    }

    @Test
    void unHerosInexistantEstIntrouvable() {
        assertRefused("HERO_NOT_FOUND", new UnequipItemCommand("p-1", "h-99", WEAPON));
    }
}
