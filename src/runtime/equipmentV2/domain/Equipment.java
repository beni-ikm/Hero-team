package runtime.equipmentV2.domain;

import runtime.equipmentV2.domain.exception.InvalidEquipmentException;
import runtime.equipmentV2.domain.partofequipment.*;

import java.util.Objects;
import java.util.Optional;

public class Equipment {

    private final EquipmentId id;
    private final EquipmentName name;
    private final EquipmentType type;
    private final DiceExpression damageDie;
    private final Ability ability;
    private final ArmorCategory category;
    private final ArmorClass baseArmorClass;
    private final DiceExpression healing;


    public Equipment(
            EquipmentId id,
            EquipmentName name,
            EquipmentType equipmentType,
            DiceExpression damageDie,
            Ability ability,
            ArmorCategory category,
            ArmorClass baseArmorClass,
            DiceExpression healing) {
        this.id = Objects.requireNonNull(id);
        this.name = Objects.requireNonNull(name);
        this.type = Objects.requireNonNull(equipmentType);
        this.damageDie = damageDie;
        this.ability = ability;
        this.category = category;
        this.baseArmorClass = baseArmorClass;
        this.healing = healing;
        ensureConsistentWithType();

    }

    private void ensureConsistentWithType() {
        boolean consistent = switch (type){
            case WEAPON -> damageDie != null && ability != null
                    && category == null && baseArmorClass == null && healing == null;
            case ARMOR -> category != null && baseArmorClass != null
                    && damageDie == null && ability == null && healing == null;
            case POTION ->  healing != null
                    && damageDie == null && ability == null && category == null && baseArmorClass == null;
        };
        if (!consistent) {
            throw new InvalidEquipmentException(type);
        }
    }


    public EquipmentId id() { return id;}

    public EquipmentName name() { return name;}

    public EquipmentType type() {return type;}

    public Optional<DiceExpression> damageDie() { return Optional.ofNullable(damageDie); }

    public Optional<Ability> ability() { return Optional.ofNullable(ability); }

    public Optional<ArmorCategory> category() { return Optional.ofNullable(category); }

    public Optional<ArmorClass> baseArmorClass() { return Optional.ofNullable(baseArmorClass); }

    public Optional<DiceExpression> healing() { return Optional.ofNullable(healing); }


}

