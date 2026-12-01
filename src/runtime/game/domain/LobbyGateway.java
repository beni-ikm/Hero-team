package runtime.game.domain;

public interface LobbyGateway {

    LaunchedLobby launch(LobbyId lobbyId, PlayerId requesterId);
}
