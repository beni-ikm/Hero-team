package runtime.lobby.domain;


import runtime.lobby.domain.exception.*;
import runtime.lobby.domain.partOfLobby.HeroId;
import runtime.lobby.domain.partOfLobby.LobbyId;
import runtime.lobby.domain.partOfLobby.LobbyStatus;
import runtime.lobby.domain.partOfLobby.PlayerId;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Lobby {

    private static final int MAX_PLAYERS = 4;

    private static final int MINIMUM_PLAYERS_TO_START = 2;

    private final LobbyId id;
    private PlayerId host;
    private final List<PlayerId> members;
    private final Map<PlayerId, HeroId> selectedHeroes;
    private LobbyStatus status;

    public Lobby(LobbyId id, PlayerId host, List<PlayerId> members, LobbyStatus status) {
        this(id, host, members, Map.of(), status);
    }

    public Lobby(LobbyId id, PlayerId host, List<PlayerId> members,
                 Map<PlayerId, HeroId> selectedHeroes, LobbyStatus status) {
        this.id = id;
        this.host = host;
        this.members = new ArrayList<>(members);
        this.selectedHeroes = new LinkedHashMap<>(selectedHeroes);
        this.status = status;
    }

    public LobbyId id() {return id;}

    public PlayerId host() {return host;}

    public List<PlayerId> members() {return List.copyOf(members); }

    public LobbyStatus status() {return status;}

    public Map<PlayerId, HeroId> selectedHeroes() {
        Map<PlayerId, HeroId> heroesInJoinOrder = new LinkedHashMap<>();
        members.stream()
                .filter(selectedHeroes::containsKey)
                .forEach(member -> heroesInJoinOrder.put(member, selectedHeroes.get(member)));
        return heroesInJoinOrder;
    }

    public int playerCount() {return members.size();}

    public int maxPlayers() {return MAX_PLAYERS;}

    public int availableSeats() {return MAX_PLAYERS - members.size();}

    public boolean isJoinable() {return status.isOpen() && hasAvailableSeat();}

    public boolean isOpen() {return status.isOpen();}

    public boolean hasMember(PlayerId playerId) {return members.contains(playerId);}

    public void join(PlayerId playerId) {
        if (status.isStarted()) {
            throw new GameAlreadyStartedException();
        }
        if (!status.isOpen()) {
            throw new LobbyClosedException();
        }
        if (hasMember(playerId)) {
            throw new AlreadyMemberException();
        }
        if (!hasAvailableSeat()) {
            throw new LobbyFullException();
        }
        members.add(playerId);
    }

    public void ensureCanSelectHero(PlayerId playerId) {
        if (status.isStarted()) {
            throw new GameAlreadyStartedException();
        }
        if (!status.isOpen() || !hasMember(playerId)) {
            throw new PlayerNotInLobbyException();
        }
    }

    public void selectedHero(PlayerId playerId, HeroId heroId) {
        ensureCanSelectHero(playerId);
        selectedHeroes.put(playerId, heroId);
    }

    public void leave(PlayerId playerId) {
        if (status.isStarted()) {
            throw new GameAlreadyStartedException();
        }
        if (!members.remove(playerId)) {
            throw new PlayerNotInLobbyException();
        }
        selectedHeroes.remove(playerId);
        if (members.isEmpty()) {
            status = LobbyStatus.close();
        } else if (host.equals(playerId)) {
            host = members.get(0);
        }
    }

    public void start(PlayerId requester) {
        if (status.isStarted()) {
            throw new GameAlreadyStartedException();
        }
        if (!status.isOpen()) {
            throw new LobbyClosedException();
        }
        if (!isHost(requester)) {
            throw new NotHostException();
        }
        if (!hasEnoughPlayersToStart()) {
            throw new NotEnoughPlayersException(MINIMUM_PLAYERS_TO_START);
        }
        if (!everyMemberHasSelectedAHero()) {
            throw new PlayersNotReadyException();
        }
        status = LobbyStatus.started();
    }

    public void closeAfterGame() {
        if (status.isStarted()) {
            status = LobbyStatus.close();
        }
    }

    private boolean isHost(PlayerId playerId) {return host.equals(playerId);}

    private boolean hasEnoughPlayersToStart() {return members.size() >= MINIMUM_PLAYERS_TO_START;}

    private boolean everyMemberHasSelectedAHero() {return members.stream().allMatch(selectedHeroes::containsKey);}

    private boolean hasAvailableSeat() {return availableSeats() > 0;}
}
