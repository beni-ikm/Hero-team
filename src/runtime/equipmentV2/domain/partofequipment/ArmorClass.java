package runtime.equipmentV2.domain.partofequipment;

import runtime.equipmentV2.domain.exception.InvalidArmorClassException;

public record ArmorClass(int value) {

    public static final int MINIMUM = 1;

    public ArmorClass{
        if(value < MINIMUM){
            throw new InvalidArmorClassException();
        }
    }
}
