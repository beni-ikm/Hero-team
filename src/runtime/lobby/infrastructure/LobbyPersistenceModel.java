package runtime.lobby.infrastructure;

import java.util.List;
import java.util.Map;

public record LobbyPersistenceModel(
        String id,
        String host,
        List<String> members,
        Map<String, String> selectedHeroes,
        String state) {}
