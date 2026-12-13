package runtime.game.application;

import runtime.game.application.port.GameHeroes;
import runtime.game.application.port.HeroStatus;
import runtime.game.domain.Game;
import runtime.game.domain.PartyMember;

import java.util.Objects;

public class GameOutputMapper {

    private final GameHeroes gameHeroes;

    public GameOutputMapper(GameHeroes gameHeroes) {
        this.gameHeroes = Objects.requireNonNull(gameHeroes);
    }

    public GameOutput toOutput(Game game) {
        return new GameOutput(
                game.id().value(),
                game.lobbyId().value(),
                game.state().name(),
                game.party().members().stream().map(this::toHero).toList());
    }

    private GameOutput.Hero toHero(PartyMember member) {
        HeroStatus status = gameHeroes.statusOf(member.heroId());
        return new GameOutput.Hero(
                member.heroId().value(),
                status.name(),
                member.playerId().value(),
                status.level(),
                status.currentHitPoints(),
                status.maxHitPoints());
    }
}
