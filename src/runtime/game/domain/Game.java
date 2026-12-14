package runtime.game.domain;

import runtime.lobby.domain.partOfLobby.LobbyId;
import runtime.lobby.domain.partOfLobby.PlayerId;
import runtime.lobby.domain.partOfLobby.HeroId;

import java.util.Objects;

public class Game {

    private final GameId id;
    private final LobbyId lobbyId;
    private final Party party;
    private GameState state;
    private HeroId winnerHeroId;

    public Game(GameId id, LobbyId lobbyId, Party party) {
        this(id, lobbyId, party, GameState.IN_PROGRESS, null);
    }

    public Game(GameId id, LobbyId lobbyId, Party party, GameState state, HeroId winnerHeroId) {
        this.id = Objects.requireNonNull(id);
        this.lobbyId = Objects.requireNonNull(lobbyId);
        this.party = Objects.requireNonNull(party);
        this.state = Objects.requireNonNull(state);
        this.winnerHeroId = winnerHeroId;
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

    public HeroId winnerHeroId() {
        return winnerHeroId;
    }

    public boolean includesHero(HeroId heroId) {
        return party.members().stream().anyMatch(member -> member.heroId().equals(heroId));
    }

    public void finish(HeroId winner) {
        if (state != GameState.IN_PROGRESS || !includesHero(winner)) {
            throw new IllegalStateException("Only a participating hero can win an active game.");
        }
        state = GameState.FINISHED;
        winnerHeroId = winner;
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
