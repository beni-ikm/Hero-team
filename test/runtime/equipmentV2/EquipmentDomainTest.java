package runtime.equipmentV2;

import org.junit.jupiter.api.Test;
import runtime.equipmentV2.domain.Equipment;
import runtime.equipmentV2.domain.EquipmentFactory;
import runtime.equipmentV2.domain.exception.InvalidArmorClassException;
import runtime.equipmentV2.domain.exception.InvalidDiceExpressionException;
import runtime.equipmentV2.domain.exception.InvalidEquipmentNameException;
import runtime.equipmentV2.domain.partofequipment.*;

import static org.junit.jupiter.api.Assertions.*;

public class EquipmentDomainTest {

    @Test
    void diceExpression_WithAndWithoutBonus_isAccepted() {
        DiceExpression weaponDie = DiceExpression.withoutBonus(1, 8);
        DiceExpression potionDie = DiceExpression.withBonus(2, 4, 2);

        assertEquals("1d8", weaponDie.valueToString());
        assertEquals("2d4+2", potionDie.valueToString());
    }

    @Test
    void diceExpression_RejectedInvalidValues_isThrown() {
        assertThrows(InvalidDiceExpressionException.class, () -> DiceExpression.withoutBonus(0, 6));
        assertThrows(InvalidDiceExpressionException.class, () -> DiceExpression.withoutBonus(1, 1));
        assertThrows(InvalidDiceExpressionException.class, () -> DiceExpression.withBonus(1, 6, -1));
    }

    @Test
    void armorClass_RejectedZeroNegative_isThrown() {
        assertDoesNotThrow(() -> new ArmorClass(1));
        assertThrows(InvalidArmorClassException.class, () -> new ArmorClass(0));
        assertThrows(InvalidArmorClassException.class, () -> new ArmorClass(-2));
    }

    @Test
    void equipmentName_RejectedBlank_isThrown() {
        assertThrows(InvalidEquipmentNameException.class, () -> new EquipmentName(""));
        assertThrows(InvalidEquipmentNameException.class, () -> new EquipmentName("   "));
    }

    @Test
    void factoryCreate_ValidEquipment_isAccepted() {
        EquipmentFactory factory = new EquipmentFactory();

        Equipment weapon = factory.createWeapon("axe", "Hache", 1, 10, Ability.STRENGTH);
        assertEquals(EquipmentType.WEAPON, weapon.type());
        assertEquals("1d10", weapon.damageDie().orElseThrow().valueToString());
        assertEquals(Ability.STRENGTH, weapon.ability().orElseThrow());
        assertTrue(weapon.category().isEmpty());
        assertTrue(weapon.healing().isEmpty());

        Equipment heavyArmor = factory.createArmor("chain-mail", "Armure de mailles", ArmorCategory.HEAVY, 16, null);
        assertEquals(EquipmentType.ARMOR, heavyArmor.type());
        assertEquals(ArmorCategory.HEAVY, heavyArmor.category().orElseThrow());
        assertEquals(16, heavyArmor.baseArmorClass().orElseThrow().value());
        assertTrue(heavyArmor.ability().isEmpty());

        Equipment potion = factory.createPotions("healing-potion", "Potion de soin", 2, 4, 2);
        assertEquals(EquipmentType.POTION, potion.type());
        assertEquals("2d4+2", potion.healing().orElseThrow().valueToString());
    }



}
