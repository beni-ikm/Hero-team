package runtime.bestiary.domain;

import java.util.List;

public interface CreatureDefinitionSource {
    List<CreatureDefinition> loadDefinitions();
}
