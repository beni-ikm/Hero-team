package runtime.game.application;

import java.util.List;

public record GameOutput(String id, String lobbyId, List<GameHeroOutput> heroes) {}
