package runtime.lobby.domain;


import runtime.lobby.domain.exception.AlreadyMemberException;
import runtime.lobby.domain.exception.GameAlreadyStartedException;
import runtime.lobby.domain.exception.LobbyClosedException;
import runtime.lobby.domain.exception.LobbyFullException;
import runtime.lobby.domain.partOfLobby.LobbyId;
import runtime.lobby.domain.partOfLobby.LobbyStatus;
import runtime.lobby.domain.partOfLobby.PlayerId;

import java.util.ArrayList;
import java.util.List;

public class Lobby {

    private static final int MAX_PLAYERS = 4;

    private final LobbyId id;
    private final PlayerId host;
    private final List<PlayerId> members;
    private final LobbyStatus status;

    public Lobby(LobbyId id, PlayerId host, List<PlayerId> members, LobbyStatus status) {
        this.id = id;
        this.host = host;
        this.members = new ArrayList<>(members);
        this.status = status;
    }

    public LobbyId id() {return id;}

    public PlayerId host() {return host;}

    public List<PlayerId> members() {return List.copyOf(members); }

    public LobbyStatus status() {return status;}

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

    private boolean hasAvailableSeat() {return availableSeats() > 0;}
}
