package runtime.game.api.dto;

import java.util.List;

public record GameResponse(String id, String lobbyId, List<Hero> heroes) {

    public record Hero(String id, String playerId) {}
}
