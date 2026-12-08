package runtime.game.application;

import runtime.game.domain.Game;

public class GameOutputMapper {

    public GameOutput toOutput(Game game) {
        return new GameOutput(
                game.id().value(),
                game.lobbyId().value(),
                game.party().members().stream()
                        .map(member -> new GameOutput.Hero(
                                member.heroId().value(), member.playerId().value()))
                        .toList());
    }
}
