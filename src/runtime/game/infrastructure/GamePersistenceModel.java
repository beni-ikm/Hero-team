package runtime.game.infrastructure;

import java.util.List;

public record GamePersistenceModel(String id, String lobbyId, List<Member> party, String state,
                                   String winnerHeroId) {

    public GamePersistenceModel(String id, String lobbyId, List<Member> party) {
        this(id, lobbyId, party, "IN_PROGRESS", null);
    }

    public record Member(String heroId, String playerId) {}
}
