package runtime.equipmentV2;

import org.junit.Test;
import static org.junit.jupiter.api.Assertions.*;
import runtime.equipmentV2.application.ConsultEquipmentUseCase;
import runtime.equipmentV2.application.EquipmentOutPutMapper;
import runtime.equipmentV2.application.EquipmentOutput;
import runtime.equipmentV2.infrastructure.EquipmentSeed;
import runtime.equipmentV2.infrastructure.InMemoryEquipmentRepository;

import java.util.List;

public class ConsultEquipmentUseCaseTest {

    private final ConsultEquipmentUseCase useCase = new ConsultEquipmentUseCase(
            new InMemoryEquipmentRepository(EquipmentSeed.items()),
            new EquipmentOutPutMapper()
    );

    @Test
    public void nineEquipment_InCatalogue_isAccepted(){
        List<EquipmentOutput> outputs = useCase.execute();
        assertEquals(9, outputs.size());
    }
    @Test
    public void equipmentWeaponContains_NameIdDiceType_isAccepted() {
        EquipmentOutput.Weapon dagger = useCase.execute().stream()
                .filter(EquipmentOutput.Weapon.class::isInstance)
                .map(EquipmentOutput.Weapon.class::cast)
                .filter(w -> w.id().equals("dagger"))
                .findFirst()
                .orElseThrow();

        assertEquals("Dague", dagger.name());
        assertEquals("WEAPON", dagger.type());
        assertEquals("1d4", dagger.damageDie());
        assertEquals("DEXTERITY", dagger.ability());
    }

    @Test
    public void equipmentLightArmorContains_NameIdCategorieClassType_isAccepted() {
        EquipmentOutput.Armor leather = useCase.execute().stream()
                .filter(EquipmentOutput.Armor.class::isInstance)
                .map(EquipmentOutput.Armor.class::cast)
                .filter(a -> a.id().equals("leather-armor"))
                .findFirst()
                .orElseThrow();

        assertNotEquals("Armure de cuir", leather.name());
        assertEquals("ARMOR", leather.type());
        assertEquals("LIGHT", leather.category());
        assertEquals(11, leather.baseArmorClass());
        assertEquals("DEXTERITY", leather.ability());
    }

    @Test
    public void equipmentHeavyArmorContains_NameIdCategorieClassType_isAccepted() {
        EquipmentOutput.Armor chainMail = useCase.execute().stream()
                .filter(EquipmentOutput.Armor.class::isInstance)
                .map(EquipmentOutput.Armor.class::cast)
                .filter(a -> a.id().equals("chain-mail"))
                .findFirst()
                .orElseThrow();

        assertEquals("Armure de mailles", chainMail.name());
        assertEquals("ARMOR", chainMail.type());
        assertEquals("HEAVY", chainMail.category());
        assertEquals(16, chainMail.baseArmorClass());
        assertNull(chainMail.ability());
    }

    @Test
    public void equipmentPotionContains_NameIdCategorieClassType_isAccepted() {
        EquipmentOutput.Potion potion = useCase.execute().stream()
                .filter(EquipmentOutput.Potion.class::isInstance)
                .map(EquipmentOutput.Potion.class::cast)
                .findFirst()
                .orElseThrow();

        assertEquals("healing-potion", potion.id());
        assertEquals("Potion de soin", potion.name());
        assertEquals("POTION", potion.type());
        assertEquals("2d4+2", potion.healing());
    }

}

