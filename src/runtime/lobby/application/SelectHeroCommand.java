package runtime.lobby.application;

public record SelectHeroCommand(String requesterPlayerId, String lobbyId, String targetPlayerId,String heroId) {
}
