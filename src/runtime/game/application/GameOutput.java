package runtime.game.application;

import java.util.List;

public record GameOutput(String id, String lobbyId, String state, List<Hero> heroes) {
    public record Hero(String heroId, String name, String playerId, int level,
                       int currentHitPoints, int maxHitPoints) {}
}
