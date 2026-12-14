package runtime.lobby.infrastructure;

import runtime.lobby.domain.Lobby;
import runtime.lobby.domain.LobbyState;
import runtime.lobby.domain.partOfLobby.HeroId;
import runtime.lobby.domain.partOfLobby.LobbyId;
import runtime.lobby.domain.partOfLobby.LobbyStatus;
import runtime.lobby.domain.partOfLobby.PlayerId;

import java.util.LinkedHashMap;
import java.util.Map;

public class LobbyPersistenceMapper {

    public LobbyPersistenceModel toPersistence(Lobby lobby){

        return new LobbyPersistenceModel(
                lobby.id().value(),
                lobby.host().value(),
                lobby.members().stream()
                        .map(PlayerId::value)
                        .toList(),
                selectedHeroesToPersistence(lobby.selectedHeroes()),
                lobby.status().valueToString()
        );
    }

    public Lobby toDomain(LobbyPersistenceModel model){

        return new Lobby(
                new LobbyId(model.id()),
                new PlayerId(model.host()),
                model.members().stream()
                        .map(PlayerId::new)
                        .toList(),
                selectedHeroesToDomain(model.selectedHeroes()),
                new LobbyStatus(LobbyState.valueOf(model.state()))
        );
    }

    private Map<String, String> selectedHeroesToPersistence(Map<PlayerId, HeroId> selectedHeroes) {
        Map<String, String> model = new LinkedHashMap<>();
        selectedHeroes.forEach((player, hero) -> model.put(player.value(), hero.value()));
        return model;
    }

    private Map<PlayerId, HeroId> selectedHeroesToDomain(Map<String, String> model) {
        Map<PlayerId, HeroId> selectedHeroes = new LinkedHashMap<>();
        model.forEach((player, hero) -> selectedHeroes.put(new PlayerId(player), new HeroId(hero)));
        return selectedHeroes;
    }

}
