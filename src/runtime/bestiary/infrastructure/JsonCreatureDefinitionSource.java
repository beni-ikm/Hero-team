package runtime.bestiary.infrastructure;

import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.json.bind.JsonbException;
import runtime.bestiary.domain.CreatureDefinition;
import runtime.bestiary.domain.CreatureDefinitionSource;

import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class JsonCreatureDefinitionSource implements CreatureDefinitionSource {

    private static final Jsonb JSONB = JsonbBuilder.create();
    private static final Type CREATURE_LIST = new ArrayList<CreatureJson>() {}.getClass().getGenericSuperclass();

    private final Path file;
    private final CreatureJsonMapper mapper;

    public JsonCreatureDefinitionSource(Path file) {
        this.file = Objects.requireNonNull(file);
        this.mapper = new CreatureJsonMapper();
    }

    @Override
    public List<CreatureDefinition> loadDefinitions() {
        List<CreatureDefinition> definitions = readCreatures().stream()
                .map(mapper::toDefinition)
                .toList();
        if (definitions.isEmpty()) {
            throw new BestiaryLoadingException("Aucune définition de créature trouvée dans " + file);
        }
        return definitions;
    }

    private List<CreatureJson> readCreatures() {
        try (Reader reader = Files.newBufferedReader(file)) {
            List<CreatureJson> creatures = JSONB.fromJson(reader, CREATURE_LIST);
            return creatures == null ? List.of() : creatures;
        } catch (IOException e) {
            throw new BestiaryLoadingException("Impossible de lire le fichier JSON : " + file, e);
        } catch (JsonbException e) {
            throw new BestiaryLoadingException("Le fichier JSON est mal formé : " + file, e);
        }
    }
}
