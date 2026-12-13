package runtime.game.domain;

public interface GameRepository {

    void save(Game game);

    Game fetchById(GameId id);
}
