package runtime.game.domain;

import runtime.lobby.domain.Lobby;

import java.util.List;

public class GameFactory {

    public Game create(Lobby startedLobby) {
        List<PartyMember> members = startedLobby.selectedHeroes().entrySet().stream()
                .map(selection -> new PartyMember(selection.getValue(), selection.getKey()))
                .toList();

        return new Game(GameId.generate(), startedLobby.id(), new Party(members));
    }
}
