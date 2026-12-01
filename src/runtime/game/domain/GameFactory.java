package runtime.game.domain;

public class GameFactory {

    public Game create(LaunchedLobby lobby) {
        return new Game(GameId.generate(), lobby.id(), new Party(lobby.members()));
    }
}
