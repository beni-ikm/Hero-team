package runtime.hero.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import runtime.hero.domain.HeroFactory;
import runtime.hero.domain.exception.HeroException;
import runtime.hero.infrastructure.InMemoryHeroRepository;
import runtime.shared.api.ApiException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CreateHeroUseCaseTest {

    private CreateHeroUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new CreateHeroUseCase(new HeroFactory(), new InMemoryHeroRepository(), new HeroOutputMapper());
    }

    // Héros avec 10 partout, sauf les valeurs passées en paramètre
    private HeroOutput create(String name, String species, String heroClass,
                              int strength, int constitution, int intelligence) {
        return useCase.execute(new CreateHeroCommand("p-1", name, species, heroClass,
                strength, 10, constitution, intelligence, 10, 10));
    }

    private HeroOutput createNamed(String name) {
        return create(name, "HUMAN", "WARRIOR", 10, 10, 10);
    }

    private void assertRefused(String code, Runnable action) {
        HeroException error = assertThrows(HeroException.class, action::run);
        assertEquals(code, error.code());
    }

    @Test
    void unNainGuerrierRecoitBonusPointsDeVieEtEquipement() {
        HeroOutput hero = create("Thorin", "DWARF", "WARRIOR", 15, 14, 8);

        assertEquals("p-1", hero.playerId());
        assertEquals(1, hero.level());
        assertEquals(0, hero.experience());
        assertEquals(16, hero.strength().score());
        assertEquals(16, hero.constitution().score());
        assertEquals(3, hero.constitution().modifier());
        assertEquals(15, hero.maxHitPoints());
        assertEquals(15, hero.currentHitPoints());
        assertEquals(List.of("LONGSWORD", "CHAIN_MAIL"), hero.equipped());
        assertEquals(List.of("LONGSWORD", "CHAIN_MAIL"), hero.inventory());
    }

    @Test
    void unRodeurRecoitArcEtArmureDeCuir() {
        HeroOutput hero = create("Legolas", "ELF", "RANGER", 10, 10, 10);

        assertEquals(List.of("BOW", "LEATHER_ARMOR"), hero.equipped());
        assertEquals(10, hero.maxHitPoints());
    }

    @Test
    void leModificateurEstArrondiVersLeBas() {
        assertEquals(-1, create("Neuf", "ELF", "RANGER", 10, 9, 10).constitution().modifier());
        assertEquals(-4, create("Trois", "ELF", "RANGER", 10, 3, 10).constitution().modifier());
    }

    @Test
    void unOrcPeutDescendreADeuxEnIntelligence() {
        HeroOutput hero = create("Grom", "ORC", "WARRIOR", 18, 10, 3);

        assertEquals(2, hero.intelligence().score());
        assertEquals(20, hero.strength().score());
    }

    @Test
    void lesNomsValidesSontAcceptes() {
        assertEquals("Jean Pierre", createNamed("Jean Pierre").name());
        assertEquals("Éowyn", createNamed("Éowyn").name());
        assertEquals("Al", createNamed("Al").name());
        assertEquals("a".repeat(30), createNamed("a".repeat(30)).name());
    }

    @Test
    void lesNomsInvalidesSontRefuses() {
        for (String name : List.of("Mage123", "Thorin!", " Thorin", "Thorin ", "A", "a".repeat(31), "")) {
            assertRefused("INVALID_HERO_NAME", () -> createNamed(name));
        }
    }

    @Test
    void leNomEstUniqueSansTenirCompteDesMajuscules() {
        createNamed("Thorin");

        assertRefused("HERO_NAME_TAKEN", () -> createNamed("thorin"));
    }

    @Test
    void uneCaracteristiqueHorsLimitesEstRefusee() {
        assertRefused("INVALID_ABILITY_SCORE", () -> create("Gimli", "HUMAN", "WARRIOR", 19, 10, 10));
        assertRefused("INVALID_ABILITY_SCORE", () -> create("Gimli", "HUMAN", "WARRIOR", 2, 10, 10));
    }

    @Test
    void uneEspeceOuUneClasseInconnueEstRefusee() {
        assertRefused("INVALID_REQUEST", () -> create("Gimli", "TROLL", "WARRIOR", 10, 10, 10));
        assertRefused("INVALID_REQUEST", () -> create("Gimli", "HUMAN", "WIZARD", 10, 10, 10));
    }

    @Test
    void unChampAbsentEstRefuse() {
        assertThrows(ApiException.class, () -> createNamed(null));
    }

    @Test
    void uneCreationRefuseeNeReservePasLeNom() {
        assertRefused("INVALID_ABILITY_SCORE", () -> create("Gimli", "HUMAN", "WARRIOR", 19, 10, 10));

        assertEquals("Gimli", createNamed("Gimli").name());
    }
}