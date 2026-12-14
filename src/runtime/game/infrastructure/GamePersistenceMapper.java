package runtime.game.infrastructure;

import runtime.game.domain.Game;
import runtime.game.domain.GameId;
import runtime.game.domain.GameState;
import runtime.game.domain.Party;
import runtime.game.domain.PartyMember;
import runtime.lobby.domain.partOfLobby.HeroId;
import runtime.lobby.domain.partOfLobby.LobbyId;
import runtime.lobby.domain.partOfLobby.HeroId;
import runtime.lobby.domain.partOfLobby.PlayerId;

public class GamePersistenceMapper {

    public GamePersistenceModel toPersistence(Game game) {
        return new GamePersistenceModel(
                game.id().value(),
                game.lobbyId().value(),
                game.party().members().stream()
                        .map(member -> new GamePersistenceModel.Member(
                                member.heroId().value(), member.playerId().value()))
                        .toList(),
                game.state().name(),
                game.winnerHeroId() == null ? null : game.winnerHeroId().value());
    }

    public Game toDomain(GamePersistenceModel model) {
        return new Game(
                new GameId(model.id()),
                new LobbyId(model.lobbyId()),
                new Party(model.party().stream()
                        .map(member -> new PartyMember(new HeroId(member.heroId()), new PlayerId(member.playerId())))
                        .toList()),
                GameState.valueOf(model.state()),
                model.winnerHeroId() == null ? null : new HeroId(model.winnerHeroId()));
    }
}
