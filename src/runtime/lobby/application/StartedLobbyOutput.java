package runtime.lobby.application;

import java.util.List;

public record StartedLobbyOutput(String lobbyId, List<SelectedHeroOutput> selectedHeroes) {}
