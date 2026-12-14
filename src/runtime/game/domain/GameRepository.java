package runtime.game.domain;

import runtime.lobby.domain.partOfLobby.HeroId;

import java.util.Optional;

public interface GameRepository {

    void save(Game game);

    Game fetchById(GameId id);

    Optional<Game> findActiveGameContaining(HeroId heroId);
}
