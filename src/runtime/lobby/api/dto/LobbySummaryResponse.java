package runtime.lobby.api.dto;

public record LobbySummaryResponse(
        String id,
        String hostId,
        int playerCount,
        int maxPlayers
) {}
