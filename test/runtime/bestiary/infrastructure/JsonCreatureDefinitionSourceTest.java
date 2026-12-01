package runtime.bestiary.infrastructure;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import runtime.bestiary.domain.BehaviorType;
import runtime.bestiary.domain.CreatureDefinition;
import runtime.bestiary.domain.DamageDice;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JsonCreatureDefinitionSourceTest {

    private static final Path PROJECT_CREATURES = Path.of("files", "creatures.json");

    @TempDir
    Path folder;

    private Path jsonFile(String content) throws IOException {
        return Files.writeString(folder.resolve("creatures.json"), content);
    }

    @Test
    void projectFile_describesGoblinOrcAndTroll() {
        List<CreatureDefinition> definitions = new JsonCreatureDefinitionSource(PROJECT_CREATURES).loadDefinitions();

        assertThat(definitions).hasSize(3);
        CreatureDefinition goblin = definitions.getFirst();
        assertThat(goblin.name().value()).isEqualTo("Gobelin");
        assertThat(goblin.attack().damage()).isEqualTo(new DamageDice(1, 6, 1));
        assertThat(goblin.behaviorType()).isEqualTo(BehaviorType.WEAKEST_HERO);
    }

    @Test
    void jsonAndInCodeSources_giveTheSameCreatures() {
        assertThat(new JsonCreatureDefinitionSource(PROJECT_CREATURES).loadDefinitions())
                .containsExactlyElementsIn(new InCodeCreatureDefinitions().loadDefinitions())
                .inOrder();
    }

    @Test
    void unknownBehavior_isRefused() throws IOException {
        Path file = jsonFile("""
                [{"name": "Spectre", "maxHitPoints": 5, "armorClass": 10, "initiativeBonus": 0,
                  "experiencePoints": 10, "behaviorType": "CLOSEST_HERO",
                  "attack": {"name": "Toucher", "bonus": 1, "damageExpression": "1d4"}}]
                """);

        assertThrows(BestiaryLoadingException.class, () -> new JsonCreatureDefinitionSource(file).loadDefinitions());
    }

    @Test
    void missingProperty_isRefused() throws IOException {
        Path file = jsonFile("""
                [{"name": "Spectre", "armorClass": 10, "initiativeBonus": 0, "experiencePoints": 10,
                  "behaviorType": "RANDOM_HERO",
                  "attack": {"name": "Toucher", "bonus": 1, "damageExpression": "1d4"}}]
                """);

        BestiaryLoadingException error = assertThrows(BestiaryLoadingException.class,
                () -> new JsonCreatureDefinitionSource(file).loadDefinitions());
        assertThat(error).hasMessageThat().contains("maxHitPoints");
    }

    @Test
    void malformedJson_isRefused() throws IOException {
        Path file = jsonFile("[{\"name\": ");

        assertThrows(BestiaryLoadingException.class, () -> new JsonCreatureDefinitionSource(file).loadDefinitions());
    }

    @Test
    void emptyList_isRefused() throws IOException {
        Path file = jsonFile("[]");

        assertThrows(BestiaryLoadingException.class, () -> new JsonCreatureDefinitionSource(file).loadDefinitions());
    }

    @Test
    void missingFile_isRefused() {
        Path file = folder.resolve("absent.json");

        assertThrows(BestiaryLoadingException.class, () -> new JsonCreatureDefinitionSource(file).loadDefinitions());
    }
}
