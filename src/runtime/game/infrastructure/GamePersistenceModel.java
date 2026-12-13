package runtime.game.infrastructure;

import java.util.List;

public record GamePersistenceModel(String id, String lobbyId, List<Member> party) {

    public record Member(String heroId, String playerId) {}
}
