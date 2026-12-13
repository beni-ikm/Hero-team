package runtime.lobby.application;

import runtime.lobby.application.port.PlayerPseudonyms;
import runtime.lobby.domain.Lobby;
import runtime.lobby.domain.partOfLobby.PlayerId;

import java.util.List;
import java.util.Objects;

public class LobbyOutputMapper {

    private final PlayerPseudonyms playerPseudonyms;

    public LobbyOutputMapper(PlayerPseudonyms playerPseudonyms) {
        this.playerPseudonyms = Objects.requireNonNull(playerPseudonyms);
    }

    public LobbyOutput toOutput(Lobby lobby){

        List<LobbyOutput.PlayerOutput> players = lobby.members().stream()
                .map(this::toPlayerOutput)
                .toList();

        return new LobbyOutput(
                lobby.id().value(),
                lobby.status().valueToString(),
                lobby.host().value(),
                players,
                lobby.availableSeats()
        );
    }

    public LobbySummaryOutput toSummary(Lobby lobby) {
        return new LobbySummaryOutput(
                lobby.id().value(),
                lobby.host().value(),
                lobby.playerCount(),
                lobby.maxPlayers()
        );
    }

    private LobbyOutput.PlayerOutput toPlayerOutput(PlayerId playerId) {
        return new LobbyOutput.PlayerOutput(
                playerId.value(),
                playerPseudonyms.pseudonymOf(playerId).orElse(null),
                null
        );
    }
}
