package runtime.game.infrastructure;

import runtime.game.domain.Game;

public class GamePersistenceMapper {

    public GamePersistenceModel toPersistence(Game game) {
        return new GamePersistenceModel(
                game.id().value(),
                game.lobbyId().value(),
                game.party().members().stream()
                        .map(member -> new GamePersistenceModel.Member(
                                member.heroId().value(), member.playerId().value()))
                        .toList());
    }
}
