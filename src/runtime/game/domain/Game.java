package runtime.game.domain;

import runtime.lobby.domain.partOfLobby.LobbyId;

import java.util.Objects;

public class Game {

    private final GameId id;
    private final LobbyId lobbyId;
    private final Party party;

    public Game(GameId id, LobbyId lobbyId, Party party) {
        this.id = Objects.requireNonNull(id);
        this.lobbyId = Objects.requireNonNull(lobbyId);
        this.party = Objects.requireNonNull(party);
    }

    public GameId id() {
        return id;
    }

    public LobbyId lobbyId() {
        return lobbyId;
    }

    public Party party() {
        return party;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Game game && id.equals(game.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
