package runtime.game.domain;

import runtime.lobby.domain.partOfLobby.LobbyId;
import runtime.lobby.domain.partOfLobby.PlayerId;

import java.util.Objects;

public class Game {

    private final GameId id;
    private final LobbyId lobbyId;
    private final Party party;
    private final GameState state = GameState.IN_PROGRESS;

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

    public GameState state() {
        return state;
    }

    public boolean includesPlayer(PlayerId playerId) {
        return party.includesPlayer(playerId);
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
