package runtime.lobby.application;

public record LobbySummaryOutput(
        String id,
        String hostId,
        int playerCount,
        int maxPlayers
) {}
