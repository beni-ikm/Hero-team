package runtime.hero.domain.race;

import org.w3c.dom.Attr;
import runtime.hero.domain.attribute.AttributeTypes;

import java.util.Map;

public enum RaceTypes {

    HUMAN(
            Map.of(
                    AttributeTypes.STRENGTH, 1,
                    AttributeTypes.DEXTERITY, 1,
                    AttributeTypes.CONSTITUTION, 1,
                    AttributeTypes.INTELLIGENCE, 1,
                    AttributeTypes.WISDOM, 1,
                    AttributeTypes.CHARISMA, 1
            )
    ),
    ELF(
            Map.of(
                    AttributeTypes.DEXTERITY, 2,
                    AttributeTypes.INTELLIGENCE, 1
            )
    ),
    DWARF(
            Map.of(
                    AttributeTypes.CONSTITUTION, 2,
                    AttributeTypes.STRENGTH, 1
            )
    ),
    ORC(
            Map.of(
                    AttributeTypes.STRENGTH, 2,
                    AttributeTypes.CONSTITUTION, 1,
                    AttributeTypes.INTELLIGENCE, -1
            )
    );

    private final Map<AttributeTypes, Integer> raceModifiers;

    RaceTypes(Map<AttributeTypes, Integer> raceModifiers) {
        this.raceModifiers = raceModifiers;
    }

    public Map<AttributeTypes, Integer> getRaceModifiers () {
        return raceModifiers;
    }

}
