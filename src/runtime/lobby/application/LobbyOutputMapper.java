package runtime.lobby.application;

import runtime.lobby.application.port.HeroLookup;
import runtime.lobby.application.port.PlayerPseudonyms;
import runtime.lobby.domain.Lobby;
import runtime.lobby.domain.partOfLobby.HeroId;
import runtime.lobby.domain.partOfLobby.PlayerId;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public class LobbyOutputMapper {

    private final PlayerPseudonyms playerPseudonyms;
    private final HeroLookup heroLookup;

    public LobbyOutputMapper(PlayerPseudonyms playerPseudonyms, HeroLookup heroLookup) {
        this.playerPseudonyms = Objects.requireNonNull(playerPseudonyms);
        this.heroLookup = Objects.requireNonNull(heroLookup);
    }

    public LobbyOutput toOutput(Lobby lobby){

        Map<PlayerId, HeroId> selectedHeroes = lobby.selectedHeroes();

        List<LobbyOutput.PlayerOutput> players = lobby.members().stream()
                .map(playerId -> toPlayerOutput(playerId, selectedHeroes.get(playerId)))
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

    private LobbyOutput.PlayerOutput toPlayerOutput(PlayerId playerId, HeroId heroId) {
        return new LobbyOutput.PlayerOutput(
                playerId.value(),
                playerPseudonyms.pseudonymOf(playerId).orElse(null),
                toHeroOutput(heroId)
        );
    }

    private LobbyOutput.HeroOutput toHeroOutput(HeroId heroId) {
        if (heroId == null) {
            return null;
        }
        return heroLookup.findById(heroId.value())
                .map(hero -> new LobbyOutput.HeroOutput(hero.id(), hero.name()))
                .orElse(new LobbyOutput.HeroOutput(heroId.value(), null));
    }
}
