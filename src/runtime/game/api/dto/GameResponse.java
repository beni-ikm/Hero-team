package runtime.game.api.dto;

import java.util.List;

public record GameResponse(String id, String lobbyId, String mode, String state,
                           String winnerHeroId, List<Hero> heroes) {
    public record Hero(String id, String name, String playerId, int level, HitPoints hitPoints) {}

    public record HitPoints(int current, int max) {}
}
