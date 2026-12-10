package runtime.game.application;

import java.util.List;

public record GameOutput(String id, String lobbyId, List<Hero> heroes) {

    public record Hero(String heroId, String playerId) {}
}
