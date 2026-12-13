package runtime.lobby.api;

import runtime.lobby.api.dto.LobbyResponse;
import runtime.lobby.api.dto.LobbySummaryResponse;
import runtime.lobby.application.LobbyOutput;
import runtime.lobby.application.LobbySummaryOutput;

import java.util.List;

public class LobbyResponseMapper {

    public LobbyResponse toResponse(LobbyOutput output){

        List<LobbyResponse.LobbyPlayerResponse> players =
            output.players().stream()
                    .map(this::toPlayerResponse)
                    .toList();

        return new LobbyResponse(
                output.id(),
                output.state(),
                output.hostId(),
                players,
                output.availableSeats()
        );
    }

    public LobbySummaryResponse toSummaryResponse(LobbySummaryOutput output) {
        return new LobbySummaryResponse(
                output.id(),
                output.hostId(),
                output.playerCount(),
                output.maxPlayers()
        );
    }

    private LobbyResponse.LobbyPlayerResponse toPlayerResponse(LobbyOutput.PlayerOutput player) {
        return new LobbyResponse.LobbyPlayerResponse(
                player.playerId(),
                player.pseudonym(),
                toHeroResponse(player.hero())
        );
    }

    private LobbyResponse.HeroResponse toHeroResponse(LobbyOutput.HeroOutput hero) {
        if (hero == null) {
            return null;
        }
        return new LobbyResponse.HeroResponse(hero.id(), hero.name());
    }
}
