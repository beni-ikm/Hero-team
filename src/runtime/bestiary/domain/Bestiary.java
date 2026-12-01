package runtime.bestiary.domain;

import runtime.bestiary.domain.exception.CreatureNotFoundException;
import runtime.bestiary.domain.exception.InvalidCreatureDefinitionException;
import runtime.dice.DiceRoller;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public final class Bestiary {
    private final Map<String, CreatureDefinition> definitions = new LinkedHashMap<>();
    private final DiceRoller dice;

    public Bestiary(CreatureDefinitionSource source, DiceRoller dice) {
        this.dice = Objects.requireNonNull(dice);
        Objects.requireNonNull(source).loadDefinitions().forEach(this::register);
    }

    public void register(CreatureDefinition definition) {
        if (definition == null) {
            throw new InvalidCreatureDefinitionException("La définition de créature est obligatoire.");
        }
        definitions.put(definition.name().catalogKey(), definition);
    }

    public boolean contains(String name) {
        return findDefinition(name).isPresent();
    }

    public Optional<CreatureDefinition> findDefinition(String name) {
        if (name == null || name.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(definitions.get(new CreatureName(name).catalogKey()));
    }

    public CreatureDefinition getDefinition(String name) {
        return findDefinition(name)
            .orElseThrow(() -> new CreatureNotFoundException(name));
    }

    public Collection<CreatureDefinition> definitions() {
        return Collections.unmodifiableCollection(definitions.values());
    }

    public Creature createCreature(String name) {
        return createCreature(name, UUID.randomUUID().toString());
    }

    public Creature createCreature(String name, String creatureId) {
        return getDefinition(name).spawn(creatureId, dice);
    }
}
